# EXHO

A mobile-first, installable music application built with React, Vite and TypeScript.

## Development

- `npm install`
- `npm run dev`

## Validation

- `npm run typecheck`
- `npm run build`

## Architecture decisions

- React + Vite + TypeScript; no Next.js server layer.
- One central API facade will normalize provider metadata.
- One global HTMLAudioElement will own playback.
- IndexedDB will be the single application database.
- The v1 application does not require a login or custom backend.
- Provider adapters must only use authorized interfaces and playback URLs.

## Build sequence

1. Project foundation
2. Responsive UI shell
3. Unified metadata API
4. Single-instance audio engine
5. Home, search and discovery
6. Artist and album pages
7. Library and playlists
8. Full player, lyrics and queue
9. Offline support and settings
10. QA, accessibility and performance
