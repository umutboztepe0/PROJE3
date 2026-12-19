package com.hrms.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Brüt maaştan net maaş hesaplayan, durumsuz (stateless) hesaplama bileşeni.
 *
 * <p>Türkiye'deki bordro mantığının SADELEŞTİRİLMİŞ bir modelidir (eğitim/portföy amaçlı):
 * SGK işçi payı, işsizlik sigortası, kümülatif gelir vergisi matrahı ve damga vergisi.
 * Asgari ücret istisnası, SGK tavanı, engelli indirimi vb. dahil değildir.
 * Oranlar ve dilimler her yıl değişir; gerçek kullanım için güncel mevzuata göre güncelleyin.</p>
 */
@Component
public class PayrollCalculator {

    static final BigDecimal SGK_RATE = new BigDecimal("0.14");
    static final BigDecimal UNEMPLOYMENT_RATE = new BigDecimal("0.01");
    static final BigDecimal STAMP_TAX_RATE = new BigDecimal("0.00759");

    /** Yıllık kümülatif gelir vergisi dilimleri (üst sınırlar) ve oranları. */
    private static final BigDecimal[] LIMITS = {
            new BigDecimal("158000"),
            new BigDecimal("330000"),
            new BigDecimal("800000"),
            new BigDecimal("4300000")
    };
    private static final BigDecimal[] RATES = {
            new BigDecimal("0.15"),
            new BigDecimal("0.20"),
            new BigDecimal("0.27"),
            new BigDecimal("0.35"),
            new BigDecimal("0.40")
    };

    public record Result(BigDecimal gross,
                         BigDecimal sgkEmployee,
                         BigDecimal unemploymentEmployee,
                         BigDecimal taxBase,
                         BigDecimal incomeTax,
                         BigDecimal stampTax,
                         BigDecimal net) {
    }

    /**
     * @param gross                  aylık brüt maaş
     * @param cumulativeTaxBasePrev  yıl başından önceki aya kadar biriken gelir vergisi matrahı
     */
    public Result calculate(BigDecimal gross, BigDecimal cumulativeTaxBasePrev) {
        BigDecimal g = money(gross);
        BigDecimal prev = cumulativeTaxBasePrev == null ? BigDecimal.ZERO : cumulativeTaxBasePrev;

        BigDecimal sgk = money(g.multiply(SGK_RATE));
        BigDecimal unemployment = money(g.multiply(UNEMPLOYMENT_RATE));
        BigDecimal taxBase = g.subtract(sgk).subtract(unemployment);

        BigDecimal incomeTax = money(taxOn(prev.add(taxBase)).subtract(taxOn(prev)));
        BigDecimal stamp = money(g.multiply(STAMP_TAX_RATE));

        BigDecimal net = g.subtract(sgk).subtract(unemployment).subtract(incomeTax).subtract(stamp);
        return new Result(g, sgk, unemployment, taxBase, incomeTax, stamp, net);
    }

    /** Kümülatif matrah üzerinden artan oranlı (dilimli) vergi. */
    BigDecimal taxOn(BigDecimal cumulative) {
        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal lower = BigDecimal.ZERO;
        for (int i = 0; i < LIMITS.length; i++) {
            if (cumulative.compareTo(lower) <= 0) {
                return tax;
            }
            BigDecimal portion = cumulative.min(LIMITS[i]).subtract(lower);
            tax = tax.add(portion.multiply(RATES[i]));
            lower = LIMITS[i];
        }
        if (cumulative.compareTo(lower) > 0) {
            tax = tax.add(cumulative.subtract(lower).multiply(RATES[RATES.length - 1]));
        }
        return tax;
    }

    private static BigDecimal money(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}
