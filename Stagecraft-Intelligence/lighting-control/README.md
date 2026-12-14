# Lighting Control

## Implemented (software/simulation)
- Fixture, preset, cue CRUD and cue approval: `/api/fixtures`, `/api/presets`, `/api/cues`.
- Rehearsal preview/simulation notice endpoint; DMX/power fields modeled.
- Lighting Studio UI with 3D beam preview (Three.js) and cue stack.

## Not implemented / safety
- No live DMX/Art-Net/sACN console output or real fixture control.
- Previews are explicitly simulations, not validated photometric calculations.
