import { cp, readFile, writeFile } from "node:fs/promises";
import { legalDocuments } from "./config.js";

await cp(new URL("../docs/legal/", import.meta.url), new URL("./legal/", import.meta.url), { recursive: true });
const documents = {};
for (const [kind, path] of Object.entries(legalDocuments)) {
  documents[kind] = await readFile(new URL(`../docs/${path}index.html`, import.meta.url), "utf8");
}
await writeFile(new URL("./legal-content.js", import.meta.url), `export const legalContent = ${JSON.stringify(documents)};\n`);
const configurationRoot = new URL("../backend/main/config/production/", import.meta.url);
const billing = JSON.parse(await readFile(new URL("billing.json", configurationRoot), "utf8"));
const application = JSON.parse(await readFile(new URL("application.json", configurationRoot), "utf8"));
const models = JSON.parse(await readFile(new URL("ultrasound_examination_neural_models.json", configurationRoot), "utf8"));
const usdAmountsMinor = {
  base: { weekly: 200, monthly: 500, sixMonth: 2800, annual: 5400 },
  pro: { weekly: 300, monthly: 1000, sixMonth: 5700, annual: 10800 },
};
const pricingPlans = billing.map((tier) => ({
  id: tier.id,
  requestCountPerDay: application.entitlements[tier.id].requestCountPerDay,
  features: Object.entries(application.entitlements[tier.id]).filter(([, value]) => value === "Available").map(([key]) => key),
  models: models.filter((model) => model.accessibility === "available" && (model.entitlement === "base" || tier.id === "pro")).map((model) => model.id),
  products: tier.products.map((product) => {
    const usdAmountMinor = usdAmountsMinor[tier.id]?.[product.period];
    if (!Number.isSafeInteger(usdAmountMinor) || usdAmountMinor <= 0) throw new Error(`Missing USD price for ${tier.id}/${product.period}`);
    return {
      period: product.period,
      prices: [
        { amountMinor: product.price.amountMinor, currency: product.price.currencyIso2Code },
        { amountMinor: usdAmountMinor, currency: "USD" },
      ],
    };
  }),
}));
await writeFile(new URL("./pricing-data.js", import.meta.url), `export const pricingPlans = ${JSON.stringify(pricingPlans, null, 2)};\n`);
const icon = await readFile(new URL("./assets/app-icon.png", import.meta.url));
const favicon = `<svg xmlns="http://www.w3.org/2000/svg" width="128" height="128" viewBox="0 0 100 100"><defs><clipPath id="corners"><rect width="100" height="100" rx="30"/></clipPath></defs><image width="100" height="100" clip-path="url(#corners)" href="data:image/png;base64,${icon.toString("base64")}"/></svg>\n`;
await writeFile(new URL("./assets/favicon.svg", import.meta.url), favicon);
