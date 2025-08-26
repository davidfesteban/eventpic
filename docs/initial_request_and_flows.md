# Eventpic — initial flow & user-provided spec

Created: 2025-08-26 22:46:12 CEST

Purpose: save the original specification and flows the user provided so nothing is lost. This document contains the verbatim initial request and a compact parsed summary for quick reference.

---

## Original spec (verbatim)

```
This is the root directory for my event photo sharing project. 

Vision: En event owner can create a new event. This will create a space where all people with the code, can access to upload pictures and download picures.

Technolgies: You are going to use: Docker Composer. Within the docker composer: MongoDB, Minio, Spring Boot. All this in the infra folder. Spring Boot will also serve the website/frontend. The frontend is in vanilla JS but splitted in class. Each class will be a custom HtmlElement or a js singleton. Like the router. Style minimalist, clean, white or dark. Like Airbnb or Instagram.

Vision flow:
When an user enter in the root domain (example.com), it will see a landing page. In the center. The name Eventpic in big floating. Down below, a try for free no need to register transparent button. On the top two items: Pricing and Sign-up / Log-in

When on sign-up:
we will do google/apple login, organiser picture, organiser name.

When on log-in, the user will see two tabs: Events, Settings.

In event it will see a card list of the events. With a picture, amount of people joined, amount of files, % of free capacity, and icons if allowed to download and if watermark applies.

In Settings, to change its name, picture. It will be visible a short uuid/hash to identify the person.

And the tier. Down below it will show a clickable tier upgrade:

Basic - 5GB of free space per event - 2 Events
Extended-with-Ads - 20GB of free space per event and - 5 Events
Premium - 100 GB of free space and 5 events
Pay-As-You-Go

On click it will trigger autopayment.

When clicking in the event, it will see a new page and four tabs:
- Gallery, Chat, People, Settings (chat and people, put it there but we will ignore it for the moment)

Gallery: Will contain all the images and videos. It will display an entire gallery of the event.
Settings: it will show options for:
- Guest can download. Yes/No
- People can download. Yes/No
- Download all available. Yes/No
- Download this space. (It will generate a zip)
- Special password: (none)
- Event Image
- Time starts.
- Custom domain: misuperevent (then it will be misuperevent.example.de, if not, the space will be found by the uuid param)
- QR should add password?
- Delete space

When creating an event, it will create automatically a new bucket in minio and the relevant information to link it in MongoDB to the owner. Also people logged in that accessed will be register in mongodb

When clicking on create new event (in the admin panel) or in the try free. If it is a guest it will show an alert that guest accounts will be only active for 5 days only, otherwise create first a new account (it is free and the button to create an account). Then it will be a stepper questions where step one: Event Name, Event Date, Event Picture and the questions from settings. Once, hit create and it will create a new space and so.

When entering in misuperevent.example.com or 
example.com/{uuid}. 

After entering. You will see in the middle a floating picture of the event. With the timer down it (if 0, just say, Let´s go!). And down a button to enter the gallery. On the top a small button of settings (which will drive you to the login or setting panel (if you are the owner)

(All communication is done via json and jwt user token, no stateful!)

When clicking on gallery, it will ask for a password. Otherwise you can misuperevent.example.com/pass?=password same like example.com/{uuid}&pass?=.... on the qr. 

All buckets must be protected. Use caddy also to make the certificates
```

---

## Parsed summary (quick reference)

- Vision
  - Event owner can create an event (a "space").
  - Anyone with the event code/URL/subdomain can access the space to upload/download pictures and videos.

- Technologies (as requested)
  - Docker Compose (infra folder) containing:
    - MongoDB (metadata & users)
    - MinIO (S3-compatible object storage for media)
    - Spring Boot (serves API + static frontend)
    - Caddy (TLS + reverse proxy / certificate management)
  - Frontend: vanilla JavaScript, class-based, each component as a custom HTMLElement or a JS singleton (router as singleton). Minimalist UI (light/dark), visual inspiration: Airbnb / Instagram.

- High-level UX flow
  - Root domain (example.com): landing page centered with big "Eventpic", "Try for free — no need to register" transparent button. Top nav: Pricing | Sign-up / Log-in.
  - Sign-up flow:
    - Google and Apple login (OAuth).
    - Organizer picture and name collected.
  - Log-in / Dashboard:
    - Two tabs: Events, Settings.
  - Events view:
    - Card list, each card shows: picture, people joined, file count, % of free capacity, icons for "download allowed" and "watermark applies".
  - Settings (user):
    - Change name, picture, show short uuid/hash to identify user.
    - Show tier and clickable upgrade CTA.
    - Tiers:
      - Basic — 5GB free per event — 2 events
      - Extended-with-Ads — 20GB free per event — 5 events
      - Premium — 100GB free per event — 5 events
      - Pay-As-You-Go
    - Clicking a tier triggers autopayment.

- Event detail page
  - Tabs: Gallery, Chat, People, Settings (Chat & People can be placeholder initially).
  - Gallery: show all images and videos of the event.
  - Event Settings (owner):
    - Guest can download (Yes/No)
    - People can download (Yes/No)
    - Download all available (Yes/No)
    - Download this space (generate ZIP)
    - Special password (optional)
    - Event image (cover)
    - Start time
    - Custom domain/slug: misuperevent -> misuperevent.example.de (else use uuid)
    - QR: option to embed password?
    - Delete space

- Event creation
  - From "Create new event" or "Try for free".
  - If guest: show alert that guest accounts active for 5 days only.
  - Otherwise require account creation (free).
  - Creation is a stepper:
    - Step 1: Event Name, Event Date, Event Picture
    - Include settings questions from event settings.
  - On creation: create new MinIO bucket + MongoDB metadata linking to owner.

- Access patterns
  - Host-based: misuperevent.example.com
  - Path-based: example.com/{uuid}
  - Entry screen for an event: floating event picture, timer (if 0 show "Let's go!"), button to enter gallery, small settings button (owner-only links to login/settings).

- Security & access
  - Communication: JSON + JWT user token (stateless).
  - Gallery: on entry ask for password if set.
    - Alternative: pass via URL param e.g. misuperevent.example.com?pass=PASSWORD or example.com/{uuid}?pass=PASSWORD
    - QR codes may include pass param.
  - MinIO buckets must be protected (private).
  - Use Caddy to obtain/manage TLS certificates.

- Additional notes & constraints
  - Guest accounts expire after 5 days (guest-only trial).
  - Users who upload or access should be registered as participants in MongoDB.
  - ZIP download should be supported (download entire space).
  - Watermarking behavior: owner-set; apply watermark on downloads when enabled.

---

## File saved

This file was written to:
```
docs/initial_request_and_flows.md
```

Keep this file as the canonical copy of the original request & flows.

---

## Suggested next steps (short checklist)

- [x] Save the original spec and flows to docs/initial_request_and_flows.md
- [x] Confirm infra scaffold is present (docker-compose, Caddyfile, .env.example)
- [x] Confirm backend & frontend scaffolds exist (Spring Boot skeleton, JWT/auth skeleton, frontend bootstrap)
- [ ] Implement SPA Google Sign-in flow + frontend-auth wiring
- [ ] Add SPA components: Dashboard (Events/Settings), Event page (Gallery/Settings), Upload flow
- [ ] Implement Event model, repository, service, controllers (bucket creation)
- [ ] Implement MinIO integration: create buckets, presigned uploads/downloads, private policy
- [ ] Implement ZIP streaming and background job handling for large exports
- [ ] Implement payments (Stripe) and tier enforcement
- [ ] Add Apple OAuth and production JWT signing (RS256) if required
- [ ] Harden security, rate-limiting, logging, and monitoring
