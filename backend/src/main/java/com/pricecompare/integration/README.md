# Live provider integration notes

`PriceProvider` is the integration seam. `DemoPriceProvider` is the only enabled provider in this starter and labels every result `DEMO`.

To add a live retailer:
1. Confirm the retailer's current developer/affiliate terms and get written permission where required.
2. Implement `PriceProvider` using the retailer's documented API/feed.
3. Store credentials only in server environment variables or a secret manager.
4. Return exact product variant, currency, stock, PIN-code coverage, product URL, and `dataMode="LIVE"`.
5. Add tests, rate limits, caching, attribution, and comply with refresh/display restrictions.

Potential credentials:
- Flipkart: affiliate/app credentials, e.g. `FLIPKART_AFFILIATE_ID`, `FLIPKART_AFFILIATE_TOKEN`, if access is granted.
- Amazon: PA-API access key, secret key, and partner tag, if eligible and approved.
- Blinkit / Swiggy Instamart / Zepto / BigBasket: no credentials are assumed or provided. You need an authorized partner API/feed or licensed provider contract; do not scrape private endpoints.
- Other sites: their own API keys/affiliate IDs as required.

Do not enable a live adapter until its legal access and response freshness requirements are verified. Do not expose API keys to frontend code.
