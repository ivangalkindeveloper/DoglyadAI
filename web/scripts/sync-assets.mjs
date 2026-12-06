import { cp, readFile, writeFile } from "node:fs/promises";
import { legalDocuments } from "../src/config.js";

const webRoot = new URL("../", import.meta.url);
const repositoryRoot = new URL("../", webRoot);

await cp(new URL("docs/legal/", repositoryRoot), new URL("legal/", webRoot), { recursive: true });
const documents = {};
for (const [kind, path] of Object.entries(legalDocuments)) {
  documents[kind] = await readFile(new URL(`docs/${path}index.html`, repositoryRoot), "utf8");
}
await writeFile(new URL("src/data/legal-content.js", webRoot), `export const legalContent = ${JSON.stringify(documents)};\n`);
const configurationRoot = new URL("backend/main/config/production/", repositoryRoot);
const billing = JSON.parse(await readFile(new URL("billing.json", configurationRoot), "utf8"));
const application = JSON.parse(await readFile(new URL("application.json", configurationRoot), "utf8"));
const models = JSON.parse(await readFile(new URL("ultrasound_examination_neural_models.json", configurationRoot), "utf8"));
const usdPrices = {
  base: {
    weekly: { amountMinor: 200, oldAmountMinor: 300 },
    monthly: { amountMinor: 500, oldAmountMinor: 700 },
    sixMonth: { amountMinor: 2800, oldAmountMinor: 3600 },
    annual: { amountMinor: 5400, oldAmountMinor: 7000 },
  },
  pro: {
    weekly: { amountMinor: 300, oldAmountMinor: 400 },
    monthly: { amountMinor: 1000, oldAmountMinor: 1300 },
    sixMonth: { amountMinor: 5700, oldAmountMinor: 7400 },
    annual: { amountMinor: 10800, oldAmountMinor: 14000 },
  },
};
const pricingPlans = billing.map((tier) => ({
  id: tier.id,
  requestCountPerDay: application.entitlements[tier.id].requestCountPerDay,
  features: Object.entries(application.entitlements[tier.id]).filter(([, value]) => value === "Available").map(([key]) => key),
  models: models.filter((model) => model.accessibility === "available" && (model.entitlement === "base" || tier.id === "pro")).map((model) => model.id),
  products: tier.products.map((product) => {
    const usdPrice = usdPrices[tier.id]?.[product.period];
    if (!Number.isSafeInteger(usdPrice?.amountMinor) || usdPrice.amountMinor <= 0 || !Number.isSafeInteger(usdPrice.oldAmountMinor) || usdPrice.oldAmountMinor <= usdPrice.amountMinor) throw new Error(`Invalid USD prices for ${tier.id}/${product.period}`);
    return {
      period: product.period,
      prices: [
        { amountMinor: product.price.amountMinor, oldAmountMinor: product.price.oldAmountMinor, currency: product.price.currencyIso2Code },
        { ...usdPrice, currency: "USD" },
      ],
    };
  }),
}));
await writeFile(new URL("src/data/pricing-data.js", webRoot), `export const pricingPlans = ${JSON.stringify(pricingPlans, null, 2)};\n`);
const icon = await readFile(new URL("assets/app-icon.png", webRoot));
const favicon = `<svg xmlns="http://www.w3.org/2000/svg" width="128" height="128" viewBox="0 0 100 100"><defs><clipPath id="corners"><rect width="100" height="100" rx="30"/></clipPath></defs><image width="100" height="100" clip-path="url(#corners)" href="data:image/png;base64,${icon.toString("base64")}"/></svg>\n`;
await writeFile(new URL("assets/favicon.svg", webRoot), favicon);
