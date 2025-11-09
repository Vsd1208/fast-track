import java.util.Objects;

public final class BigListInt {
    private static final int BASE = 10;

    private static final class Node {
        int d;
        Node prev, next;

        Node(int d) {
            this.d = d;
        }
    }

    private Node head;
    private Node tail;
    private int sign;

    public BigListInt(String s) {
        Objects.requireNonNull(s);
        s = s.trim();
        if (s.isEmpty())
            throw new NumberFormatException("Empty string");
        int pos = 0;
        int sg = +1;
        if (s.charAt(0) == '+') {
            pos++;
        } else if (s.charAt(0) == '-') {
            sg = -1;
            pos++;
        }
        while (pos < s.length() && s.charAt(pos) == '0')
            pos++;
        if (pos >= s.length()) {
            this.head = this.tail = new Node(0);
            this.sign = +1;
            return;
        }
        for (int i = s.length() - 1; i >= pos; --i) {
            char c = s.charAt(i);
            if (!Character.isDigit(c))
                throw new NumberFormatException("Invalid char '" + c + "'");
            int dig = c - '0';
            Node n = new Node(dig);
            if (head == null)
                head = tail = n;
            else {
                n.next = head;
                head.prev = n;
                head = n;
            }
        }
        this.sign = sg;
        normalize();
    }

    private BigListInt() {
    }

    private void normalize() {
        while (tail != null && tail.d == 0 && tail != head) {
            tail = tail.prev;
            tail.next = null;
        }
        if (head == null) {
            head = tail = new Node(0);
            sign = +1;
            return;
        }
        if (head == tail && head.d == 0)
            sign = +1;
    }

    private static BigListInt zero() {
        BigListInt z = new BigListInt();
        z.head = z.tail = new Node(0);
        z.sign = +1;
        return z;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        if (isZero())
            return "0";
        if (sign < 0)
            sb.append('-');
        Node cur = tail;
        while (cur != null) {
            sb.append((char) ('0' + cur.d));
            cur = cur.prev;
        }
        return sb.toString();
    }

    private boolean isZero() {
        return head == tail && head.d == 0;
    }

    private BigListInt cloneMagnitude() {
        BigListInt r = new BigListInt();
        Node cur = head;
        Node prevNew = null;
        while (cur != null) {
            Node n = new Node(cur.d);
            if (prevNew == null)
                r.head = n;
            else {
                prevNew.prev = n;
                n.next = prevNew;
            }
            prevNew = n;
            cur = cur.next;
        }
        r.head = r.tail = null;
        cur = head;
        while (cur != null) {
            Node n = new Node(cur.d);
            if (r.head == null)
                r.head = r.tail = n;
            else {
                r.tail.next = n;
                n.prev = r.tail;
                r.tail = n;
            }
            cur = cur.next;
        }
        r.sign = +1;
        r.normalize();
        return r;
    }

    private static int compareAbs(BigListInt a, BigListInt b) {
        int lena = 0, lenb = 0;
        Node ca = a.head, cb = b.head;
        while (ca != null) {
            lena++;
            ca = ca.next;
        }
        while (cb != null) {
            lenb++;
            cb = cb.next;
        }
        if (lena != lenb)
            return Integer.compare(lena, lenb);
        ca = a.tail;
        cb = b.tail;
        while (ca != null && cb != null) {
            if (ca.d != cb.d)
                return Integer.compare(ca.d, cb.d);
            ca = ca.prev;
            cb = cb.prev;
        }
        return 0;
    }

    public int compareTo(BigListInt other) {
        if (this.sign != other.sign)
            return Integer.compare(this.sign, other.sign);
        int cmp = compareAbs(this, other);
        return this.sign >= 0 ? cmp : -cmp;
    }

    private static BigListInt addAbs(BigListInt a, BigListInt b) {
        BigListInt res = new BigListInt();
        res.head = res.tail = null;
        int carry = 0;
        Node pa = a.head, pb = b.head;
        while (pa != null || pb != null || carry != 0) {
            int da = (pa != null) ? pa.d : 0;
            int db = (pb != null) ? pb.d : 0;
            int sum = da + db + carry;
            int dig = sum % BASE;
            carry = sum / BASE;
            Node n = new Node(dig);
            if (res.head == null)
                res.head = res.tail = n;
            else {
                res.tail.next = n;
                n.prev = res.tail;
                res.tail = n;
            }
            if (pa != null)
                pa = pa.next;
            if (pb != null)
                pb = pb.next;
        }
        res.sign = +1;
        res.normalize();
        return res;
    }

    private static BigListInt subAbs(BigListInt a, BigListInt b) {
        BigListInt res = new BigListInt();
        res.head = res.tail = null;
        int borrow = 0;
        Node pa = a.head, pb = b.head;
        while (pa != null || pb != null) {
            int da = (pa != null) ? pa.d : 0;
            int db = (pb != null) ? pb.d : 0;
            int cur = da - db - borrow;
            if (cur < 0) {
                cur += BASE;
                borrow = 1;
            } else
                borrow = 0;
            Node n = new Node(cur);
            if (res.head == null)
                res.head = res.tail = n;
            else {
                res.tail.next = n;
                n.prev = res.tail;
                res.tail = n;
            }
            if (pa != null)
                pa = pa.next;
            if (pb != null)
                pb = pb.next;
        }
        res.sign = +1;
        res.normalize();
        return res;
    }

    public BigListInt add(BigListInt b) {
        if (this.sign == b.sign) {
            BigListInt r = addAbs(this, b);
            r.sign = this.sign;
            r.normalize();
            return r;
        } else {
            int cmp = compareAbs(this, b);
            if (cmp == 0)
                return zero();
            if (cmp > 0) {
                BigListInt r = subAbs(this, b);
                r.sign = this.sign;
                r.normalize();
                return r;
            } else {
                BigListInt r = subAbs(b, this);
                r.sign = b.sign;
                r.normalize();
                return r;
            }
        }
    }

    public BigListInt subtract(BigListInt b) {
        if (this.sign != b.sign) {
            BigListInt r = addAbs(this, b);
            r.sign = this.sign;
            r.normalize();
            return r;
        } else {
            int cmp = compareAbs(this, b);
            if (cmp == 0)
                return zero();
            if (cmp > 0) {
                BigListInt r = subAbs(this, b);
                r.sign = this.sign;
                r.normalize();
                return r;
            } else {
                BigListInt r = subAbs(b, this);
                r.sign = -this.sign;
                r.normalize();
                return r;
            }
        }
    }

    private static BigListInt mulByDigit(BigListInt a, int digit) {
        if (digit == 0)
            return zero();
        if (a.isZero())
            return zero();
        BigListInt r = new BigListInt();
        r.head = r.tail = null;
        int carry = 0;
        Node p = a.head;
        while (p != null || carry != 0) {
            int da = (p != null) ? p.d : 0;
            long prod = (long) da * (long) digit + carry;
            int dig = (int) (prod % BASE);
            carry = (int) (prod / BASE);
            Node n = new Node(dig);
            if (r.head == null)
                r.head = r.tail = n;
            else {
                r.tail.next = n;
                n.prev = r.tail;
                r.tail = n;
            }
            if (p != null)
                p = p.next;
        }
        r.sign = +1;
        r.normalize();
        return r;
    }

    private void shiftLeftDigits(int k) {
        if (isZero())
            return;
        for (int i = 0; i < k; ++i) {
            Node n = new Node(0);
            n.next = head;
            head.prev = n;
            head = n;
        }
    }

    public BigListInt multiply(BigListInt b) {
        if (this.isZero() || b.isZero())
            return zero();
        BigListInt res = zero();
        res.head = res.tail = null;
        res.sign = +1;
        Node pb = b.head;
        int shift = 0;
        while (pb != null) {
            if (pb.d != 0) {
                BigListInt tmp = mulByDigit(this, pb.d);
                if (!tmp.isZero())
                    tmp.shiftLeftDigits(shift);
                res = res.add(tmp);
            }
            shift++;
            pb = pb.next;
        }
        res.sign = this.sign * b.sign;
        res.normalize();
        return res;
    }

    private void mulBaseAddDigit(int d) {
        if (isZero()) {
            head.d = d;
            tail = head;
            normalize();
            return;
        }
        Node nzero = new Node(0);
        nzero.next = head;
        head.prev = nzero;
        head = nzero;
        Node cur = head;
        int carry = d;
        while (cur != null && carry != 0) {
            int s = cur.d + carry;
            cur.d = s % BASE;
            carry = s / BASE;
            cur = cur.next;
        }
        if (carry != 0) {
            Node n = new Node(carry);
            tail.next = n;
            n.prev = tail;
            tail = n;
        }
        normalize();
    }

    private static boolean absGE(BigListInt a, BigListInt b) {
        return compareAbs(a, b) >= 0;
    }

    private void subtractInPlaceAbs(BigListInt b) {
        Node pa = this.head;
        Node pb = b.head;
        int borrow = 0;
        while (pa != null) {
            int da = pa.d;
            int db = (pb != null) ? pb.d : 0;
            int cur = da - db - borrow;
            if (cur < 0) {
                cur += BASE;
                borrow = 1;
            } else
                borrow = 0;
            pa.d = cur;
            pa = pa.next;
            if (pb != null)
                pb = pb.next;
        }
        normalize();
    }

    public BigListInt[] divMod(BigListInt divisor) {
        if (divisor.isZero())
            throw new ArithmeticException("Division by zero");
        BigListInt dividend = this;
        if (dividend.isZero())
            return new BigListInt[] { zero(), zero() };
        if (compareAbs(dividend, divisor) < 0) {
            BigListInt q0 = zero();
            BigListInt r0 = dividend.cloneMagnitude();
            r0.sign = +1;
            q0.sign = +1;
            return new BigListInt[] { q0, r0 };
        }
        BigListInt rem = zero();
        rem.head = rem.tail = null;
        rem.sign = +1;

        BigListInt quot = new BigListInt();
        quot.head = quot.tail = null;
        quot.sign = +1;
        Node cur = dividend.tail;
        while (cur != null) {
            int d = cur.d;
            // rem = rem * BASE + d
            if (rem.head == null) {
                rem.head = rem.tail = new Node(d);
            } else {
                rem.mulBaseAddDigit(d);
            }
            int qdigit = 0;
            for (int t = BASE - 1; t >= 1; --t) {
                BigListInt prod = mulByDigit(divisor, t);
                if (absGE(rem, prod)) {
                    qdigit = t;
                    rem.subtractInPlaceAbs(prod);
                    break;
                }
            }
            Node qn = new Node(qdigit);
            if (quot.head == null)
                quot.head = quot.tail = qn;
            else {
                quot.tail.next = qn;
                qn.prev = quot.tail;
                quot.tail = qn;
            }
            cur = cur.prev;
        }
        BigListInt finalQuot = new BigListInt();
        finalQuot.head = finalQuot.tail = null;
        Node qcur = quot.head;
        while (qcur != null) {
            int digit = qcur.d;
            Node n = new Node(digit);
            if (finalQuot.head == null)
                finalQuot.head = finalQuot.tail = n;
            else {
                finalQuot.tail.next = n;
                n.prev = finalQuot.tail;
                finalQuot.tail = n;
            }
            qcur = qcur.next;
        }
        if (finalQuot.head != null) {
            Node p = finalQuot.head;
            Node prev = null;
            while (p != null) {
                Node nxt = p.next;
                p.next = prev;
                p.prev = nxt;
                prev = p;
                p = nxt;
            }
            Node oldHead = finalQuot.head;
            finalQuot.head = finalQuot.tail;
            finalQuot.tail = oldHead;
        }
        if (finalQuot.head == null)
            finalQuot = zero();
        finalQuot.sign = +1;
        finalQuot.normalize();
        rem.sign = +1;
        rem.normalize();

        return new BigListInt[] { finalQuot, rem };
    }

    public BigListInt pow(int e) {
        if (e < 0)
            throw new IllegalArgumentException("Negative exponent not supported");
        BigListInt base = this.cloneMagnitude();
        base.sign = +1;
        BigListInt result = new BigListInt("1");
        BigListInt cur = base;
        int exp = e;
        while (exp > 0) {
            if ((exp & 1) == 1)
                result = result.multiply(cur);
            exp >>= 1;
            if (exp > 0)
                cur = cur.multiply(cur);
        }
        result.sign = (this.sign < 0 && (e % 2 == 1)) ? -1 : +1;
        result.normalize();
        return result;
    }

    public static BigListInt gcd(BigListInt a, BigListInt b) {
        BigListInt x = a.cloneMagnitude();
        x.sign = +1;
        BigListInt y = b.cloneMagnitude();
        y.sign = +1;
        while (!y.isZero()) {
            BigListInt[] dm = x.divMod(y);
            BigListInt r = dm[1];
            x = y;
            y = r;
        }
        x.sign = +1;
        return x;
    }

    public static void main(String[] args) {
        BigListInt a = new BigListInt("12345678901234567890");
        BigListInt b = new BigListInt("9876543210");
        System.out.println("a = " + a);
        System.out.println("b = " + b);

        BigListInt sum = a.add(b);
        System.out.println("a + b = " + sum);

        BigListInt diff = a.subtract(b);
        System.out.println("a - b = " + diff);

        BigListInt prod = a.multiply(b);
        System.out.println("a * b = " + prod);

        BigListInt[] dm = a.divMod(b);
        System.out.println("a / b = " + dm[0]);
        System.out.println("a % b = " + dm[1]);

        BigListInt p = new BigListInt("2").pow(60);
        System.out.println("2^60 = " + p);

        BigListInt g1 = new BigListInt("270");
        BigListInt g2 = new BigListInt("192");
        System.out.println("gcd(270,192) = " + BigListInt.gcd(g1, g2));
    }
}
