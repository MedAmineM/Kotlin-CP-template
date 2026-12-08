---
title: Output formatting & the locale trap
tags: format, locale, decimal comma, printf, String.format, double, precision, scientific notation
---
`"%.6f".format(x)` and `String.format("%.6f", x)` use the **default locale**. On a machine set to French
(France or Morocco) that prints `3,141593` — a comma — so your local tests "fail" or, on a judge with a non-US
locale, you get WA. Always pass `Locale.US`:

```kotlin
fmt(x, 9)                                    // template helper: String.format(Locale.US, "%.9f", x)
String.format(java.util.Locale.US, "%.9f", x)
out.println(x)                               // template writer uses fmt(x, 10) for Double
```

`x.toString()` on a `Double` is locale-independent but switches to scientific notation (`1.0E-5`) for small or
large values — never print raw doubles. For exact decimal output of a big rational answer use
`BigDecimal(...).setScale(k, RoundingMode.HALF_UP).toPlainString()`.

Codeforces' Kotlin 1.9/2.x entries are started with `-Duser.language=en -Duser.region=US`, but the 1.7 entry and
your own laptop are not — `fmt` makes it a non-issue everywhere.
