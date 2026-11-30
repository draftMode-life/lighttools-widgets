# Universal Today Card connector v1 (Android V013)
Add to an existing private Desk without changing its storage, keys or routes. Existing Family and School modes remain unchanged.

## Setup JSON
```json
{"format":"lighttools-widget-v1","mode":"universal","name":"Example Desk","desk":"https://example.netlify.app/o/example?key=PRIVATE_DESK_KEY","feed":"https://example.netlify.app/.netlify/functions/widget?deskId=example&mode=universal","token":"REPLACE_WITH_43_CHARACTER_BASE64URL_READ_TOKEN"}
```
The setup is a confidential credential bundle. Generate only after authenticating the specific Desk; never include global admin credentials. Desk and feed must use HTTPS and same host/port. Desk path must end in deskId and have a private key. Feed uses the standardized function path and no key/token query parameter. Issue a cryptographically random 32-byte base64url token, store only its hash scoped to the Desk and mode, support revocation. No account or central registry required. The endpoint must independently authenticate the bearer token and bind it to the requested Desk before returning data. Return 401/403 on invalid credentials. No redirects. No write actions. Use Cache-Control: private, no-store. Never return credentials in the feed.

## GET feed
Authorization: Bearer <read token>
```json
{"version":1,"format":"lighttools-today-v1","heading":"Today · Tuesday, 1 Dec","sections":[{"title":"Appointments","total":2,"limit":3,"items":[{"type":"appointment","time":"09:00","label":"Team meeting"},{"type":"appointment","time":"15:30","label":"Review"}]},{"title":"Tasks","total":4,"limit":3,"items":[{"type":"task","label":"Send report","done":false},{"type":"task","label":"Review budget","done":false},{"type":"task","label":"Confirm dates","done":false}]},{"title":"Finances","total":2,"items":[{"type":"value","label":"Available","value":"1.480,00 €"},{"type":"value","label":"Spent today","value":"42,50 €"}]}]}
```
Ordered sections; omit disabled/empty sections. Use the same Today Card projection for web and feed. Supported row fields: label (required), time (optional), value (optional, right-aligned), type (text, appointment, task, value, counter, progress), done (boolean for task). Counters and progress use a formatted value such as "3 / 5" or "60%"; no graphical progress bar in v1. All rows and More open the private Desk; no state mutation from widget. No HTML. Keep response below 64 KiB, title <=60 characters, label <=240, value <=40, time <=24. Up to 10 visible sections; size-dependent limits (1–8 items per section). More counts undisplayed items, total must include all relevant items. Feed order expresses editorial priority. Widget details require explicit local opt-in. Tokens and Desk URLs remain local app preferences. No APK update required for new tools using this exact contract. Routes not fitting the canonical path require a compatible private launch alias or future contract extension.

## Acceptance checks for each new connector
Valid setup and feed; reject wrong Desk, revoked token and anonymous requests; no global admin key; empty/overflow/long text; opt-out; update widget; open exact private Desk; disconnect and revoke; no changes to existing Desk data. Android physical-device checks remain required.
