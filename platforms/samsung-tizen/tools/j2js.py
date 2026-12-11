#!/usr/bin/env python3
"""Java -> JavaScript converter for the vanillaOS Fire TV sources.

Turns the Android Canvas UI classes (VanillaView, StylesUI, Gfx, Style, Prefs, Sfx, Onboarding)
into JavaScript modules that run on top of app/js/android.js, so the Tizen build draws exactly
what the Fire TV build draws. Re-run it whenever the Java changes:

    python3 platforms/samsung-tizen/tools/j2js.py

Each Java class becomes a closure: fields are `let` variables and methods are functions, so
Java's implicit `this` works unchanged. The closure returns an object whose properties are
live getters/setters for every field plus every method, for code that uses `v.field`.

Hand-written replacements live in app/js/overrides.js as blocks:
    //@override Class.method      (replaces every overload of that method)
    //@add Class                   (extra code appended inside the class closure)
    //@wrap Class.method          (keeps the converted method as method$raw and puts this code in front of it)
    //@end
"""
import os, re, sys

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..', '..'))
SRC = os.path.join(ROOT, 'app', 'src', 'com', 'joshclark', 'vanillaos')
OUT = os.path.join(ROOT, 'platforms', 'samsung-tizen', 'app', 'js', 'gen')
OVR = os.path.join(ROOT, 'platforms', 'samsung-tizen', 'app', 'js', 'overrides.js')

# (file, class, kind) kind: 'static' (only statics) or 'instance' (single-instance closure factory)
JOBS = [
    ('Support.java', 'Style', 'static'),
    ('Support.java', 'Prefs', 'static'),
    ('Support.java', 'Gfx', 'static'),
    ('Sfx.java', 'Sfx', 'static'),
    ('StylesUI.java', 'StylesUI', 'static'),
    ('VanillaView.java', 'VanillaView', 'instance'),
    ('Onboarding.java', 'Onboarding', 'instance'),
]

PRIMS = {'int', 'float', 'long', 'double', 'boolean', 'char', 'byte', 'short', 'void', 'var'}
INTS = {'int', 'long', 'short', 'byte'}
MODS = {'public', 'private', 'protected', 'static', 'final', 'abstract', 'synchronized', 'native',
        'transient', 'volatile', 'strictfp', 'default'}
JS_RESERVED = {'in', 'function', 'let', 'delete', 'typeof', 'with', 'arguments', 'eval', 'await',
               'yield', 'export', 'debugger', 'self', 'of', 'undefined', 'NaN', 'Infinity', 'Object',
               'Number', 'Symbol', 'Array', 'Date', 'Map', 'Set', 'Function', 'String', 'Boolean'}
# identifiers above are renamed only when they are Java *variables/methods* (lowercase use sites)
RENAME = {k: k + '_' for k in ['in', 'function', 'let', 'delete', 'typeof', 'with', 'arguments', 'eval',
                               'await', 'yield', 'export', 'debugger', 'self', 'of', 'undefined']}
KEYWORD_PAREN = {'if', 'while', 'for', 'switch', 'catch', 'synchronized', 'return', 'case', 'throw',
                 'else', 'do', 'new', 'yield', 'assert'}

WARN = []

# ------------------------------------------------------------------------------------------- lexer
TOKEN_RE = re.compile(r'''
  (?P<ws>\s+)
 |(?P<comment>//[^\n]*|/\*[\s\S]*?\*/)
 |(?P<string>"(?:\\.|[^"\\\n])*")
 |(?P<char>'(?:\\.|[^'\\\n])+')
 |(?P<number>0[xX][0-9a-fA-F_]+[lL]?|(?:\d[\d_]*\.?[\d_]*|\.\d[\d_]*)(?:[eE][+-]?\d+)?[fFdDlL]?)
 |(?P<ident>[A-Za-z_$][\w$]*)
 |(?P<op>>>>=|<<=|>>=|>>>|\.\.\.|->|::|\+\+|--|&&|\|\||==|!=|<=|>=|\+=|-=|\*=|/=|%=|&=|\|=|\^=|<<|>>|[{}()\[\];,.=<>!~?:+\-*/&|^%@])
''', re.X)


class T:
    __slots__ = ('k', 's', 'line')

    def __init__(self, k, s, line=0):
        self.k, self.s, self.line = k, s, line

    def __repr__(self):
        return '%s:%r' % (self.k, self.s)


def lex(src):
    out, i, line = [], 0, 1
    while i < len(src):
        m = TOKEN_RE.match(src, i)
        if not m:
            raise SyntaxError('lex error at %d: %r' % (i, src[i:i + 30]))
        k = m.lastgroup
        s = m.group(k)
        out.append(T(k, s, line))
        line += s.count('\n')
        i = m.end()
    return out


def sig(toks):
    return [i for i, t in enumerate(toks) if t.k not in ('ws', 'comment')]


def is_sig(t):
    return t.k not in ('ws', 'comment')


def text(toks):
    return ''.join(t.s for t in toks)


def matching(toks, S):
    """map sig position -> sig position of matching bracket"""
    m, st = {}, []
    pairs = {'(': ')', '[': ']', '{': '}'}
    for p, i in enumerate(S):
        s = toks[i].s
        if toks[i].k != 'op':
            continue
        if s in pairs:
            st.append(p)
        elif s in (')', ']', '}'):
            if st:
                q = st.pop()
                m[q] = p
                m[p] = q
    return m


# ------------------------------------------------------------------------------------- type parse
def parse_type(toks, S, p, allow_void=True):
    """Return sig index just after a type starting at sig p, or None. Sets attrs via tuple."""
    n = len(S)
    if p >= n:
        return None
    t = toks[S[p]]
    if t.k != 'ident':
        return None
    if not (t.s in PRIMS or t.s[0].isupper()):
        return None
    if t.s == 'void' and not allow_void:
        return None
    q = p + 1
    while q + 1 < n and toks[S[q]].s == '.' and toks[S[q + 1]].k == 'ident' and toks[S[q + 1]].s[0].isupper():
        q += 2
    if q < n and toks[S[q]].s == '<':
        depth = 0
        while q < n:
            s = toks[S[q]].s
            if s == '<':
                depth += 1
            elif s == '>':
                depth -= 1
            elif s == '>>':
                depth -= 2
            elif s == '>>>':
                depth -= 3
            elif s in (',', '.', '?', '[', ']', '&') or toks[S[q]].k == 'ident':
                pass
            else:
                return None
            q += 1
            if depth <= 0:
                break
        if depth != 0:
            return None
    while q + 1 < n and toks[S[q]].s == '[' and toks[S[q + 1]].s == ']':
        q += 2
    return q


def type_name(toks, S, p, q):
    return ''.join(toks[S[i]].s for i in range(p, q))


# ------------------------------------------------------------------------------- body conversion
class Ctx:
    def __init__(self, cls, kind, int_names, float_names):
        self.cls = cls
        self.kind = kind
        self.int_names = int_names
        self.float_names = float_names
        self.rcount = 0


def tok(s, k='op'):
    return T(k, s)


def array_default(base):
    if base in ('float', 'double'):
        return 'F'
    if base in ('int', 'long'):
        return 'I'
    if base == 'short':
        return 'S'
    if base == 'byte':
        return 'B'
    if base == 'boolean':
        return 'Z'
    if base == 'char':
        return 'C'
    return 'L'


def convert_array_init(toks, S, M, p):
    """sig p is '{' of an array initializer: convert braces -> brackets recursively. Returns end sig."""
    e = M[p]
    toks[S[p]].s = '['
    toks[S[e]].s = ']'
    q = p + 1
    expect = True
    while q < e:
        s = toks[S[q]].s
        if s == '{' and expect:
            q = convert_array_init(toks, S, M, q) + 1
            expect = False
            continue
        if s in ('(', '[', '{') and q in M:
            q = M[q] + 1
            expect = False
            continue
        expect = s == ','
        q += 1
    return e


def pass_literals(toks):
    for t in toks:
        if t.k == 'number':
            s = t.s.replace('_', '')
            if s[:2].lower() == '0x':
                long_ = s[-1] in 'lL'
                if long_:
                    s = s[:-1]
                v = int(s, 16)
                if not long_ and v > 0x7FFFFFFF:
                    s = '(%s|0)' % s
            else:
                if s[-1] in 'fFdD':
                    s = s[:-1]
                    if re.fullmatch(r'\d+', s):
                        s += '.0'
                elif s[-1] in 'lL':
                    s = s[:-1]
                if s.endswith('.'):
                    s = s + '0'
                if len(s) > 1 and s[0] == '0' and s.isdigit():
                    s = str(int(s, 8))
            t.s = s
        elif t.k == 'char':
            inner = t.s[1:-1]
            if inner == '"':
                inner = '\\"'
            elif inner == "\\'":
                inner = "'"
            t.s = '"' + inner + '"'
            t.k = 'string'
        elif t.k == 'ident' and t.s in RENAME:
            pass


def pass_misc_tokens(toks):
    """annotations, fully qualified R, `final`, reserved-word renames"""
    S = sig(toks)
    M = matching(toks, S)
    kill = set()
    for p, i in enumerate(S):
        t = toks[i]
        if t.s == '@' and p + 1 < len(S) and toks[S[p + 1]].k == 'ident' and toks[S[p + 1]].s != 'interface':
            kill.add(i)
            kill.add(S[p + 1])
            if p + 2 < len(S) and toks[S[p + 2]].s == '(':
                for q in range(p + 2, M[p + 2] + 1):
                    kill.add(S[q])
        elif t.k == 'ident' and t.s == 'final':
            kill.add(i)
            # swallow following whitespace
            if i + 1 < len(toks) and toks[i + 1].k == 'ws':
                kill.add(i + 1)
        elif t.k == 'ident' and t.s in RENAME:
            prev = toks[S[p - 1]].s if p > 0 else ''
            if prev != '.':
                t.s = RENAME[t.s]
    # com.joshclark.vanillaos.R -> R
    return [t for i, t in enumerate(toks) if i not in kill]


def strip_qualified(src):
    return src.replace('com.joshclark.vanillaos.', '')


def pass_new(toks, ctx):
    S = sig(toks)
    M = matching(toks, S)
    p = 0
    n = len(S)
    repl = []  # (sig_start, sig_end_inclusive, [tokens]) applied right-to-left
    while p < n:
        t = toks[S[p]]
        if t.k == 'ident' and t.s == 'new':
            q = parse_type(toks, S, p + 1)
            if q is None:
                # new int[...]: parse_type handles prims; anything else -> skip
                p += 1
                continue
            base = toks[S[p + 1]].s
            # parse_type swallowed trailing [] pairs for `new T[]{...}`; detect dims
            tn = type_name(toks, S, p + 1, q)
            if q < n and toks[S[q]].s == '[':
                # new T[e1][e2]...
                dims = []
                r = q
                while r < n and toks[S[r]].s == '[':
                    e = M[r]
                    if e == r + 1:
                        break
                    dims.append(text(toks[S[r] + 1:S[e]]))
                    r = e + 1
                while r + 1 < n and toks[S[r]].s == '[' and toks[S[r + 1]].s == ']':
                    r += 2
                d = array_default(base)
                if len(dims) == 1:
                    code = 'jarr(%s, "%s")' % (dims[0], d)
                else:
                    code = 'jarrN([%s], "%s")' % (', '.join(dims), d)
                repl.append((p, r - 1, [tok(code, 'ident')]))
                p = r
                continue
            if tn.endswith('[]') and q < n and toks[S[q]].s == '{':
                convert_array_init(toks, S, M, q)
                repl.append((p, q - 1, []))
                p = q + 1
                continue
            if q < n and toks[S[q]].s == '(':
                e = M[q]
                raw = re.sub(r'<.*', '', tn)
                args = text(toks[S[q] + 1:S[e]]).strip()
                after = toks[S[e + 1]].s if e + 1 < n else ''
                if after == '{':
                    # anonymous class
                    be = M[e + 1]
                    if raw == 'Runnable' or raw.endswith('Runnable'):
                        ctx.rcount += 1
                        name = '$r%d' % ctx.rcount
                        body_toks = toks[S[e + 1] + 1:S[be]]
                        bS = sig(body_toks)
                        # find `run ( ) {`
                        k = 0
                        while k < len(bS) and body_toks[bS[k]].s != 'run':
                            k += 1
                        bM = matching(body_toks, bS)
                        ob = k + 3
                        inner = body_toks[bS[ob] + 1:bS[bM[ob]]]
                        for it in inner:
                            if it.k == 'ident' and it.s == 'this':
                                it.s = name
                        repl.append((p, be, [tok('(function %s() {' % name, 'ident')] + inner + [tok('})', 'op')]))
                        p = be + 1
                        continue
                    WARN.append('%s: anonymous class %s at line %d' % (ctx.cls, raw, t.line))
                    p = be + 1
                    continue
                if raw in ('ArrayList', 'LinkedList', 'ArrayDeque', 'CopyOnWriteArrayList', 'List', 'Vector'):
                    if not args or re.fullmatch(r'\d+', args):
                        repl.append((p, e, [tok('[]')]))
                    else:
                        repl.append((p, q, [tok('jlist(', 'ident')]))
                        p = q + 1
                        continue
                    p = e + 1
                    continue
                if raw in ('HashMap', 'LinkedHashMap', 'TreeMap', 'ConcurrentHashMap', 'WeakHashMap'):
                    repl.append((p, q, [tok('new JMap(', 'ident')]))
                    p = q + 1
                    continue
                if raw in ('HashSet', 'LinkedHashSet', 'TreeSet'):
                    repl.append((p, q, [tok('new JSet(', 'ident')]))
                    p = q + 1
                    continue
                if '<' in tn:
                    repl.append((p + 1, q - 1, [tok(raw, 'ident')]))
                p = q
                continue
        p += 1
    for a, b, new in sorted(repl, key=lambda x: -x[0]):
        toks[S[a]:S[b] + 1] = new
    return toks


def pass_catch_lambda(toks, ctx):
    S = sig(toks)
    M = matching(toks, S)
    repl = []
    n = len(S)
    for p in range(n):
        t = toks[S[p]]
        if t.k == 'ident' and t.s == 'catch' and p + 1 < n and toks[S[p + 1]].s == '(':
            e = M[p + 1]
            name = toks[S[e - 1]].s
            repl.append((p + 1, e, [tok('(' + name + ')')]))
        elif t.s == '->':
            t.s = '=>'
            # typed lambda params: ( Type a , Type b ) =>
            if p > 0 and toks[S[p - 1]].s == ')':
                o = M[p - 1]
                names = []
                q = o + 1
                ok = True
                while q < p - 1:
                    r = parse_type(toks, S, q)
                    if r is not None and r < p - 1 and toks[S[r]].k == 'ident':
                        names.append(toks[S[r]].s)
                        q = r + 1
                    elif toks[S[q]].k == 'ident':
                        names.append(toks[S[q]].s)
                        q += 1
                    else:
                        ok = False
                        break
                    if q < p - 1:
                        if toks[S[q]].s != ',':
                            ok = False
                            break
                        q += 1
                if ok:
                    repl.append((o, p - 1, [tok('(' + ', '.join(names) + ')')]))
        elif t.s == '::':
            if p > 0 and toks[S[p - 1]].s in ('this', 'self'):
                repl.append((p - 1, p, []))
            else:
                t.s = '.'
    for a, b, new in sorted(repl, key=lambda x: -x[0]):
        toks[S[a]:S[b] + 1] = new
    return toks


def pass_decls(toks, ctx, record=None, defaults=False):
    """local declarations -> let; for-each -> of; array initializers"""
    S = sig(toks)
    M = matching(toks, S)
    n = len(S)
    repl = []
    in_case = False
    p = 0
    for_init = set()
    for q in range(n - 1):
        if toks[S[q]].s == 'for' and toks[S[q + 1]].s == '(':
            for_init.add(q + 2)
    while p < n:
        t = toks[S[p]]
        prev = toks[S[p - 1]].s if p > 0 else '{'
        if t.s in ('case', 'default') and prev in ('{', '}', ';', ':'):
            in_case = True
        start = prev in ('{', '}', ';') or p in for_init or (prev == ':' and in_case)
        if prev == ':' and in_case:
            in_case = False
        if start and t.k == 'ident':
            q = parse_type(toks, S, p)
            if q is not None and q < n and toks[S[q]].k == 'ident' and toks[S[q]].s not in ('instanceof',) \
                    and q + 1 < n and toks[S[q + 1]].s in ('=', ';', ',', ':', '['):
                tn = type_name(toks, S, p, q)
                base = re.sub(r'<.*|\[\]', '', tn)
                is_arr = tn.endswith('[]')
                # gather declarator names & convert array initializers
                r = q
                names = []
                while r < n:
                    names.append(toks[S[r]].s)
                    r += 1
                    while r + 1 < n and toks[S[r]].s == '[' and toks[S[r + 1]].s == ']':
                        repl.append((r, r + 1, []))
                        is_arr = True
                        r += 2
                    if defaults and r < n and toks[S[r]].s != '=':
                        d = 'null' if is_arr else ('0' if base in INTS or base in ('float', 'double') else 'false' if base == 'boolean' else '"\\0"' if base == 'char' else 'null')
                        repl.append((r - 1, r - 1, [T(toks[S[r - 1]].k, toks[S[r - 1]].s), tok(' = ' + d, 'ident')]))
                    if r < n and toks[S[r]].s == ':' and p in for_init:
                        repl.append((r, r, [tok(' of ', 'ident')]))
                        break
                    if r < n and toks[S[r]].s == '=':
                        r += 1
                        if is_arr and toks[S[r]].s == '{':
                            convert_array_init(toks, S, M, r)
                        depth = 0
                        while r < n:
                            s = toks[S[r]].s
                            if s in ('(', '[', '{'):
                                r = M.get(r, r) + 1
                                continue
                            if s in (',', ';', ')'):
                                break
                            r += 1
                    if r < n and toks[S[r]].s == ',':
                        r += 1
                        continue
                    break
                if base in INTS and not is_arr:
                    ctx.int_names.update(names)
                elif base in ('float', 'double') and not is_arr:
                    ctx.float_names.update(names)
                if record is not None:
                    record.extend(names)
                repl.append((p, q - 1, [tok('let', 'ident')]))
                p = q
                continue
        p += 1
    for a, b, new in sorted(repl, key=lambda x: -x[0]):
        toks[S[a]:S[b] + 1] = new
    return toks


def unary_end(toks, S, M, k):
    n = len(S)
    while k < n and toks[S[k]].s in ('-', '+', '!', '~', '++', '--'):
        k += 1
    if k >= n:
        return k
    t = toks[S[k]]
    if t.s == '(':
        c = cast_at(toks, S, M, k)
        if c:
            return unary_end(toks, S, M, c[1] + 1)
        k = M[k] + 1
    elif t.k == 'ident' and t.s == 'new':
        k += 1
        while k < n and (toks[S[k]].k == 'ident' or toks[S[k]].s in ('.', '<', '>', ',')):
            k += 1
        if k < n and toks[S[k]].s in ('(', '['):
            k = M[k] + 1
    elif t.k in ('ident', 'number', 'string', 'char'):
        k += 1
    else:
        return k
    while k < n:
        s = toks[S[k]].s
        if s == '.' and k + 1 < n:
            k += 2
        elif s in ('(', '[') and k in M:
            k = M[k] + 1
        elif s in ('++', '--'):
            k += 1
        else:
            break
    return k


def cast_at(toks, S, M, p):
    """if sig p is '(' starting a cast, return (type, close_sig)"""
    n = len(S)
    if toks[S[p]].s != '(' or p + 1 >= n:
        return None
    q = parse_type(toks, S, p + 1, allow_void=False)
    if q is None or q >= n or toks[S[q]].s != ')':
        return None
    tn = type_name(toks, S, p + 1, q)
    if p > 0:
        pt = toks[S[p - 1]]
        if (pt.k == 'ident' and pt.s not in ('return', 'case', 'throw', 'else', 'yield', 'do')) or pt.s in (')', ']'):
            return None
        if pt.k in ('number', 'string'):
            return None
    if q + 1 >= n:
        return None
    nx = toks[S[q + 1]]
    prim = tn in PRIMS
    if prim:
        if not (nx.k in ('ident', 'number', 'string', 'char') or nx.s in ('(', '-', '+', '!', '~')):
            return None
    else:
        if tn.isupper() and nx.k != 'ident':
            return None
        if not (nx.k in ('ident', 'number', 'string', 'char') or nx.s == '('):
            return None
    return (tn, q)


def pass_casts(toks, ctx):
    S = sig(toks)
    M = matching(toks, S)
    casts = []
    for p in range(len(S)):
        if toks[S[p]].s == '(':
            c = cast_at(toks, S, M, p)
            if c:
                casts.append((p, c[0], c[1]))
    for p, tn, q in reversed(casts):
        S = sig(toks)
        M = matching(toks, S)
        if tn in ('int', 'long', 'short', 'byte', 'char'):
            e = unary_end(toks, S, M, q + 1)
            fn = {'int': '$i(', 'long': 'Math.trunc(', 'short': '$s16(', 'byte': '$b8(', 'char': '$c16('}[tn]
            # insert ')' after operand, replace cast tokens with fn
            end_i = S[e - 1]
            toks[end_i + 1:end_i + 1] = [tok(')')]
            toks[S[p]:S[q] + 1] = [tok(fn, 'ident')]
        else:
            # drop the cast; keep a space if needed
            toks[S[p]:S[q] + 1] = []
    return toks


def pass_this(toks, ctx):
    S = sig(toks)
    kill = set()
    for p, i in enumerate(S):
        t = toks[i]
        if t.k == 'ident' and t.s == 'this':
            if p + 1 < len(S) and toks[S[p + 1]].s == '.':
                kill.add(i)
                kill.add(S[p + 1])
            else:
                t.s = 'self'
    return [t for i, t in enumerate(toks) if i not in kill]


def pass_methods_rename(toks, ctx):
    """.length() -> .length ; .split( -> .jsplit( ; .replace( -> .jreplace( ; instanceof prims"""
    S = sig(toks)
    kill = set()
    for p, i in enumerate(S):
        t = toks[i]
        if t.s == '.' and p + 3 < len(S):
            a, b, c = toks[S[p + 1]], toks[S[p + 2]], toks[S[p + 3]]
            if a.s == 'length' and b.s == '(' and c.s == ')':
                kill.add(S[p + 2])
                kill.add(S[p + 3])
            elif a.s in ('split', 'replace', 'replaceAll', 'matches', 'getBytes') and b.s == '(':
                a.s = 'j' + a.s
        if t.k == 'ident' and t.s == 'instanceof' and p + 1 < len(S):
            nx = toks[S[p + 1]]
            if nx.s in ('Boolean', 'Number', 'String', 'Integer', 'Long', 'Float', 'Double'):
                t.s = 'instanceof'
                nx.s = '$J' + nx.s
    return [t for i, t in enumerate(toks) if i not in kill]


def _intish_tok(t, ctx):
    if t.k == 'number':
        return re.fullmatch(r'\d+', t.s) is not None
    if t.k == 'ident':
        return t.s in ctx.int_names and t.s not in ctx.float_names
    return False


def _is_prim_cast_close(toks, S, M, p):
    """sig p is ')' closing a primitive cast?"""
    if toks[S[p]].s != ')' or p not in M:
        return False
    o = M[p]
    return o + 2 == p and toks[S[o + 1]].s in PRIMS


def pass_int_div(toks, ctx, where):
    """Java int/int division truncates; JS doesn't. Wrap provable int divisions in $idiv(a, b)."""
    S = sig(toks)
    M = matching(toks, S)
    n = len(S)
    fixes = []
    for p in range(1, n - 1):
        if toks[S[p]].s != '/':
            continue
        # ---- left operand (walk back over a postfix chain)
        a = p - 1
        lt = toks[S[a]]
        left_int = False
        if lt.k in ('ident', 'number'):
            left_int = _intish_tok(lt, ctx)
            st = a
        elif lt.s == ')' and a in M:
            o = M[a]
            if o > 0 and toks[S[o - 1]].k == 'ident' and toks[S[o - 1]].s not in KEYWORD_PAREN:
                name = toks[S[o - 1]].s
                left_int = name in ('size', 'length', 'round', '$i', 'indexOf', 'abs_i')
                st = o - 1
            else:
                inner = [toks[S[q]] for q in range(o + 1, a)]
                left_int = bool(inner) and all(
                    (x.k == 'ident' and _intish_tok(x, ctx)) or (x.k == 'number' and _intish_tok(x, ctx)) or
                    (x.k == 'op' and x.s in ('+', '-', '*', '%', '(', ')')) for x in inner)
                st = o
        else:
            continue
        while st >= 2 and toks[S[st - 1]].s == '.' and toks[S[st - 2]].k == 'ident':
            st -= 2
        if st > 0 and toks[S[st - 1]].s == '.' and toks[S[st - 2]].s == ')':
            continue
        if not left_int:
            continue
        before = toks[S[st - 1]].s if st > 0 else ''
        if before in ('*', '/', '%') or _is_prim_cast_close(toks, S, M, st - 1):
            WARN.append('%s.%s: int division needs a manual look (line %d)' % (ctx.cls, where, toks[S[p]].line))
            continue
        # ---- right operand
        rt = toks[S[p + 1]]
        if rt.s == '(':
            continue
        if not _intish_tok(rt, ctx):
            if not (rt.k == 'ident' and p + 3 < n and toks[S[p + 2]].s == '.' and toks[S[p + 3]].s in ('size', 'length')):
                continue
        e = unary_end(toks, S, M, p + 1)
        if e < n and toks[S[e]].s in ('*', '/', '%'):
            pass  # (a / b) * c is fine: we wrap a / b only
        fixes.append((st, p, e - 1))
    for st, p, e in sorted(fixes, key=lambda x: -x[0]):
        S = sig(toks)
        toks[S[e] + 1:S[e] + 1] = [tok(')')]
        toks[S[p]] = tok(',')
        toks[S[st]:S[st]] = [tok('$idiv(', 'ident')]
    return toks


def convert_body(toks, ctx, where='?', defaults=False):
    toks = pass_misc_tokens(toks)
    pass_literals(toks)
    toks = pass_new(toks, ctx)
    toks = pass_catch_lambda(toks, ctx)
    toks = pass_decls(toks, ctx, defaults=defaults)
    toks = pass_int_div(toks, ctx, where)
    toks = pass_casts(toks, ctx)
    if ctx.kind == 'instance':
        toks = pass_this(toks, ctx)
    toks = pass_methods_rename(toks, ctx)
    return toks


# ---------------------------------------------------------------------------------- class parsing
def find_class(toks, name):
    S = sig(toks)
    M = matching(toks, S)
    for p in range(len(S) - 1):
        if toks[S[p]].s == 'class' and toks[S[p + 1]].s == name:
            q = p + 2
            while toks[S[q]].s != '{':
                q += 1
            return toks[S[q] + 1:S[M[q]]]
    raise KeyError(name)


class Member:
    def __init__(self, kind, name, static, toks, params=None, line=0, ptypes=None):
        self.kind, self.name, self.static, self.toks = kind, name, static, toks
        self.params = params or []
        self.ptypes = ptypes or []
        self.line = line


def parse_members(body, cls):
    S = sig(body)
    M = matching(body, S)
    n = len(S)
    p = 0
    members = []
    while p < n:
        start = p
        mods = set()
        while p < n:
            s = body[S[p]].s
            if s in MODS:
                mods.add(s)
                p += 1
            elif s == '@' and body[S[p + 1]].s != 'interface':
                p += 2
                if p < n and body[S[p]].s == '(':
                    p = M[p] + 1
            else:
                break
        if p >= n:
            break
        t = body[S[p]]
        if t.s == ';':
            p += 1
            continue
        if t.s in ('class', 'interface', 'enum') or (t.s == '@' and body[S[p + 1]].s == 'interface'):
            q = p
            while body[S[q]].s != '{':
                q += 1
            members.append(Member('nested', body[S[p + 1]].s, 'static' in mods, None, line=t.line))
            p = M[q] + 1
            continue
        if t.s == '{':
            e = M[p]
            members.append(Member('init', '', 'static' in mods, body[S[p] + 1:S[e]], line=t.line))
            p = e + 1
            continue
        if t.s == '<':  # generic method
            d = 0
            while True:
                s = body[S[p]].s
                d += s.count('<') - s.count('>')
                p += 1
                if d <= 0:
                    break
        # constructor?
        if body[S[p]].s == cls and p + 1 < n and body[S[p + 1]].s == '(':
            e = M[p + 1]
            params, ptypes = parse_params(body, S, p + 2, e)
            q = e + 1
            while body[S[q]].s != '{':
                q += 1
            be = M[q]
            members.append(Member('ctor', cls, False, body[S[q] + 1:S[be]], params, t.line, ptypes))
            p = be + 1
            continue
        q = parse_type(body, S, p)
        if q is None:
            raise SyntaxError('%s: cannot parse member at line %d: %s' % (cls, t.line, text(body[S[p]:S[min(p + 8, n - 1)]])))
        tn = type_name(body, S, p, q)
        name = body[S[q]].s
        if q + 1 < n and body[S[q + 1]].s == '(':
            e = M[q + 1]
            params, ptypes = parse_params(body, S, q + 2, e)
            r = e + 1
            while r < n and body[S[r]].s not in ('{', ';'):
                r += 1
            if body[S[r]].s == ';':
                p = r + 1
                continue
            be = M[r]
            members.append(Member('method', name, 'static' in mods, body[S[r] + 1:S[be]], params, t.line, ptypes))
            members[-1].ret = tn
            p = be + 1
            continue
        # field declaration: up to ';' at depth 0
        r = q
        while r < n and body[S[r]].s != ';':
            if body[S[r]].s in ('(', '[', '{'):
                r = M[r] + 1
                continue
            r += 1
        members.append(Member('field', name, 'static' in mods, body[S[p]:S[r] + 1], line=t.line))
        members[-1].ftype = tn
        p = r + 1
    return members


def parse_params(body, S, a, b):
    """sig range [a, b) inside parens -> list of param names (varargs as ...name)"""
    names, types = [], []
    p = a
    while p < b:
        while body[S[p]].s in ('final',) or body[S[p]].s == '@':
            if body[S[p]].s == '@':
                p += 2
            else:
                p += 1
        q = parse_type(body, S, p)
        tn = type_name(body, S, p, q)
        var = False
        if body[S[q]].s == '...':
            var = True
            q += 1
        nm = body[S[q]].s
        nm = RENAME.get(nm, nm)
        names.append(('...' if var else '') + nm)
        types.append(tn)
        q += 1
        while q < b and body[S[q]].s in ('[', ']'):
            q += 1
        if q < b and body[S[q]].s == ',':
            q += 1
        p = q
    return names, types


# ------------------------------------------------------------------------------------- overrides
WRAP = {}


def load_overrides():
    ov, add = {}, {}
    if not os.path.exists(OVR):
        return ov, add
    cur, buf = None, []
    for line in open(OVR, encoding='utf-8'):
        m = re.match(r'\s*//@(override|add|wrap)\s+([\w.]+)', line)
        if m:
            cur = (m.group(1), m.group(2))
            buf = []
            continue
        if re.match(r'\s*//@end', line):
            if cur:
                if cur[0] == 'override':
                    ov[cur[1]] = ''.join(buf)
                elif cur[0] == 'wrap':
                    WRAP[cur[1]] = ''.join(buf)
                else:
                    add[cur[1]] = add.get(cur[1], '') + ''.join(buf)
            cur = None
            continue
        if cur:
            buf.append(line)
    return ov, add


def indent(s, pre='  '):
    return '\n'.join((pre + l) if l.strip() else l for l in s.split('\n'))


# ---------------------------------------------------------------------------------- emit a class
def emit_class(fname, cls, kind, ov, add):
    src = strip_qualified(open(os.path.join(SRC, fname), encoding='utf-8').read())
    toks = lex(src)
    body = find_class(toks, cls)
    members = parse_members(body, cls)
    ctx = Ctx(cls, kind, set(), set())
    # first pass: collect int/float field names
    for m in members:
        if m.kind == 'field':
            base = re.sub(r'<.*|\[\]', '', m.ftype)
            if base in INTS and not m.ftype.endswith('[]'):
                for nm in field_names(m, ctx):
                    ctx.int_names.add(nm)
            elif base in ('float', 'double') and not m.ftype.endswith('[]'):
                for nm in field_names(m, ctx):
                    ctx.float_names.add(nm)

    statics_fields, inst_fields, statics_methods, inst_methods = [], [], [], []
    static_names, inst_names = [], []
    method_groups = {}
    ctor = None
    nested = []
    for m in members:
        if m.kind == 'nested':
            nested.append(m.name)
            continue
        if m.kind == 'ctor':
            ctor = m
            continue
        if m.kind == 'method':
            method_groups.setdefault((m.static, m.name), []).append(m)
            continue
        if m.kind in ('field', 'init'):
            (statics_fields if m.static or kind == 'static' else inst_fields).append(m)

    def conv_field(m):
        if m.kind == 'init':
            body = convert_body([T(t.k, t.s, t.line) for t in m.toks], ctx, 'init')
            return '{' + text(body) + '}', []
        t2 = [T(t.k, t.s, t.line) for t in m.toks]
        # strip modifiers at the front
        S = sig(t2)
        p = 0
        while toks_s(t2, S, p) in MODS:
            p += 1
        t2 = t2[S[p]:]
        names = []
        conv = convert_body(t2, ctx, 'field ' + m.name, defaults=True)
        names = field_names_js(conv)
        return text(conv), names

    def conv_method(ms, static):
        name = ms[0].name
        key = '%s.%s' % (cls, name)
        if key in ov:
            return ov[key].rstrip() + '\n'
        if key in WRAP:
            raw = conv_method_raw(ms, name)
            raw = re.sub(r'\bfunction %s\(' % re.escape(name), 'function %s$raw(' % name, raw, count=1)
            return raw + WRAP[key].rstrip() + '\n'
        return conv_method_raw(ms, name)

    def conv_method_raw(ms, name):
        out = []
        if len(ms) == 1:
            m = ms[0]
            body = convert_body([T(t.k, t.s, t.line) for t in m.toks], ctx, name)
            out.append('function %s(%s) {%s}\n' % (name, ', '.join(m.params), text(body)))
        else:
            arities = {}
            for m in ms:
                ar = len(m.params)
                if any(p.startswith('...') for p in m.params):
                    ar = -1
                if ar in arities:
                    WARN.append('%s.%s: overloads with same arity %d (lines %d, %d) — need override' %
                                (cls, name, ar, arities[ar].line, m.line))
                arities[ar] = m
                body = convert_body([T(t.k, t.s, t.line) for t in m.toks], ctx, name)
                out.append('function %s$%s(%s) {%s}\n' % (name, ar if ar >= 0 else 'v', ', '.join(m.params), text(body)))
            disp = 'function %s() {\n    switch (arguments.length) {\n' % name
            for ar, m in sorted(arities.items()):
                if ar >= 0:
                    disp += '      case %d: return %s$%d.apply(null, arguments);\n' % (ar, name, ar)
            if -1 in arities:
                disp += '      default: return %s$v.apply(null, arguments);\n' % name
            else:
                disp += '      default: throw new Error("%s.%s: bad arity " + arguments.length);\n' % (cls, name)
            disp += '    }\n  }\n'
            out.append(disp)
        return ''.join(out)

    lines = []
    lines.append('// Generated from %s by tools/j2js.py — do not edit; put changes in overrides.js.' % fname)
    if nested:
        lines.append('// nested classes provided by runtime.js: %s' % ', '.join(nested))
    lines.append('var %s = (function () {' % cls)
    lines.append('  const $S = {};')
    for m in statics_fields:
        code, names = conv_field(m)
        static_names.extend(names)
        lines.append(indent(code.strip()))
    for (st, name), ms in method_groups.items():
        if st or kind == 'static':
            lines.append(indent(conv_method(ms, True).rstrip()))
            statics_methods.append(name)
    if kind == 'instance':
        params = ', '.join(ctor.params) if ctor else ''
        lines.append('  function %s(%s) {' % (cls, params))
        lines.append('    const self = this instanceof %s ? this : Object.create(%s.prototype);' % (cls, cls))
        lines.append('    for (const k of $SK) Object.defineProperty(self, k, Object.getOwnPropertyDescriptor($S, k));')
        if fname == 'VanillaView.java':
            base = [b for b in ['invalidate', 'postInvalidate', 'postInvalidateOnAnimation', 'getContext', 'getWidth', 'getHeight', 'post', 'postDelayed', 'removeCallbacks', 'setFocusable', 'requestFocus', 'isShown', 'hasWindowFocus'] if (False, b) not in method_groups]
            lines.append('    const {%s} = ViewBase(self);' % ', '.join(base))
        for m in inst_fields:
            code, names = conv_field(m)
            inst_names.extend(names)
            lines.append(indent(code.strip(), '    '))
        for (st, name), ms in method_groups.items():
            if not st:
                lines.append(indent(conv_method(ms, False).rstrip(), '    '))
                inst_methods.append(name)
        if cls + '.' in ''.join(add.keys()) or cls in add:
            pass
        if cls in add:
            lines.append(indent(add[cls].rstrip(), '    '))
            for nm in re.findall(r'^function (\w+)', add[cls], re.M):
                if nm not in inst_methods:
                    inst_methods.append(nm)
        for nm in inst_names:
            lines.append('    Object.defineProperty(self, "%s", {get: () => %s, set: (v$) => { %s = v$; }, enumerable: true, configurable: true});' % (nm, nm, nm))
        for nm in inst_methods:
            lines.append('    self.%s = %s;' % (nm, nm))
        if ctor:
            ckey = '%s.<init>' % cls
            if ckey in ov:
                lines.append(indent(ov[ckey].rstrip(), '    '))
            else:
                body = convert_body([T(t.k, t.s, t.line) for t in ctor.toks], ctx, '<init>')
                b = re.sub(r'\bsuper\s*\([^;]*\)\s*;', '', text(body))
                lines.append('    {%s}' % b)
        lines.append('    return self;')
        lines.append('  }')
    else:
        if cls in add:
            lines.append(indent(add[cls].rstrip()))
            for nm in re.findall(r'^function (\w+)', add[cls], re.M):
                if nm not in statics_methods:
                    statics_methods.append(nm)
            for nm in re.findall(r'^(?:let|var|const) (\w+)', add[cls], re.M):
                if nm not in static_names:
                    static_names.append(nm)
    for nm in static_names:
        lines.append('  Object.defineProperty($S, "%s", {get: () => %s, set: (v$) => { %s = v$; }, enumerable: true, configurable: true});' % (nm, nm, nm))
    for nm in statics_methods:
        lines.append('  $S.%s = %s;' % (nm, nm))
    if kind == 'instance':
        lines.append('  const $SK = Object.keys($S);')
        lines.append('  for (const k of $SK) Object.defineProperty(%s, k, Object.getOwnPropertyDescriptor($S, k));' % cls)
        lines.append('  return %s;' % cls)
    else:
        lines.append('  return $S;')
    lines.append('})();')
    return '\n'.join(lines) + '\n'


def toks_s(toks, S, p):
    return toks[S[p]].s if p < len(S) else ''


def field_names(m, ctx):
    t2 = [T(t.k, t.s, t.line) for t in m.toks]
    S = sig(t2)
    p = 0
    while toks_s(t2, S, p) in MODS:
        p += 1
    conv = convert_body(t2[S[p]:], Ctx(ctx.cls, ctx.kind, set(), set()))
    return field_names_js(conv)


def field_names_js(conv):
    S = sig(conv)
    M = matching(conv, S)
    names = []
    if not S or conv[S[0]].s != 'let':
        return names
    p = 1
    n = len(S)
    names.append(conv[S[p]].s)
    while p < n:
        s = conv[S[p]].s
        if s in ('(', '[', '{') and p in M:
            p = M[p] + 1
            continue
        if s == ',' and p + 1 < n:
            names.append(conv[S[p + 1]].s)
        p += 1
    return names


def main():
    os.makedirs(OUT, exist_ok=True)
    ov, add = load_overrides()
    for fname, cls, kind in JOBS:
        js = emit_class(fname, cls, kind, ov, add)
        path = os.path.join(OUT, cls + '.js')
        open(path, 'w', encoding='utf-8').write(js)
        print('wrote', os.path.relpath(path, ROOT), '(%d lines)' % js.count('\n'))
    used = set(ov.keys())
    if WARN:
        print('\n'.join('warning: ' + w for w in WARN))


if __name__ == '__main__':
    main()
