# Widget Visite

App Android con un solo widget: le visite di oggi su NRGRank e PadelMetrix, con istogramma delle 24 ore, ora del picco e pagina più vista. Dati da Cloudflare Web Analytics.

## Installare
Ogni modifica su `main` compila da sola l'APK. Lo trovi in **Releases** (WidgetVisite.apk): scaricalo dal telefono e installalo.

## Configurare
Nell'app servono quattro dati:
- **Token API**: Cloudflare → My Profile → API Tokens → Create Token → Custom, permesso *Account → Account Analytics → Read*.
- **Account ID**: nella dashboard Cloudflare, colonna di destra di qualsiasi dominio.
- **Site tag** di ciascun sito: Web Analytics → il sito → la sigla nell'indirizzo della pagina (`.../web-analytics/site/<site tag>`).

Il widget si aggiorna circa ogni 30 minuti; toccalo per aggiornarlo subito.
