package tubeskalkulator;

import java.math.BigDecimal;
import java.math.MathContext;

public class KalkulatorLogic {

    private String s;
    private int pos;
    private boolean derajat = true;
    private double ans = 0;

    public void setDerajat(boolean derajat) {
        this.derajat = derajat;
    }

    public String hitung(String ekspresi) {
        try {
            s = ekspresi;
            pos = 0;
            double h = tambahKurang();
            if (pos < s.length() || Double.isNaN(h) || Double.isInfinite(h)) {
                return "Error";
            }
            ans = h;
            BigDecimal x = BigDecimal.valueOf(h).round(new MathContext(12)).stripTrailingZeros();
            double besar = Math.abs(h);
            return besar == 0 || (besar >= 1e-9 && besar < 1e12) ? x.toPlainString() : x.toString();
        } catch (RuntimeException ex) {
            return "Error";
        }
    }

    private boolean ambil(String t) {
        if (s.startsWith(t, pos)) {
            pos += t.length();
            return true;
        }
        return false;
    }

    private double tambahKurang() {
        double v = kaliBagi();
        while (true) {
            if (ambil("+")) v += kaliBagi();
            else if (ambil("−")) v -= kaliBagi();
            else return v;
        }
    }

    private double kaliBagi() {
        double v = minus();
        while (true) {
            if (ambil("×")) v *= minus();
            else if (ambil("÷")) v /= minus();
            else if (ambil("mod")) v %= minus();
            else if (pos < s.length() && "(πe√sctlaA0123456789".indexOf(s.charAt(pos)) >= 0) {
                v *= minus(); // perkalian tanpa tanda, contoh: 2π
            } else return v;
        }
    }

    private double minus() {
        return ambil("−") ? -minus() : pangkat();
    }

    private double pangkat() {
        double v = nilai();
        while (true) {
            if (ambil("!")) v = faktorial(v);
            else if (ambil("²")) v = v * v;
            else if (ambil("³")) v = v * v * v;
            else if (ambil("%")) v = v / 100;
            else break;
        }
        return ambil("^") ? Math.pow(v, minus()) : v;
    }

    private double nilai() {
        if (ambil("asin(")) return keSudut(Math.asin(tutup()));
        if (ambil("acos(")) return keSudut(Math.acos(tutup()));
        if (ambil("atan(")) return keSudut(Math.atan(tutup()));
        if (ambil("sin(")) return bersih(Math.sin(keRadian(tutup())));
        if (ambil("cos(")) return bersih(Math.cos(keRadian(tutup())));
        if (ambil("tan(")) {
            double r = keRadian(tutup());
            if (Math.abs(Math.cos(r)) < 1e-12) throw new ArithmeticException("tan tidak terdefinisi");
            return bersih(Math.tan(r));
        }
        if (ambil("log(")) return Math.log10(tutup());
        if (ambil("ln(")) return Math.log(tutup());
        if (ambil("√(")) return Math.sqrt(tutup());
        if (ambil("cbrt(")) return Math.cbrt(tutup());
        if (ambil("abs(")) return Math.abs(tutup());
        if (ambil("(")) return tutup();
        if (ambil("π")) return Math.PI;
        if (ambil("e")) return Math.E;
        if (ambil("Ans")) return ans;

        int awal = pos;
        while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) {
            pos++;
        }
        return Double.parseDouble(s.substring(awal, pos));
    }

    // isi kurung; kurung tutup di akhir boleh tidak diketik
    private double tutup() {
        double v = tambahKurang();
        if (!ambil(")") && pos < s.length()) throw new IllegalArgumentException();
        return v;
    }

    private double keRadian(double x) {
        return derajat ? Math.toRadians(x) : x;
    }

    private double keSudut(double x) {
        return derajat ? Math.toDegrees(x) : x;
    }

    private double bersih(double x) {
        return Math.abs(x) < 1e-12 ? 0 : x;
    }

    private double faktorial(double n) {
        if (n < 0 || n != Math.floor(n) || n > 170) throw new IllegalArgumentException();
        double hasil = 1;
        for (int i = 2; i <= n; i++) hasil *= i;
        return hasil;
    }
}