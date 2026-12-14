# Stage Management

Maps to implemented backend/frontend stage-domain capabilities.

## Implemented
- Venue and stage inventory: `Venue`, `Stage` entities/controllers (`/api/venues`, `/api/stages`).
- Stage layout revisions (scene graph JSON, camera, current revision): `/api/stages/{stageId}/layouts`, version/export endpoints.
- 3D stage designer UI: `frontend/src/pages/StageDesignerPage.tsx` + `frontend/src/three/StageScene.tsx` (R3F/Three.js simulated twin).
- Stage asset palette, transform inspector, revision save/create.

## Notes
3D/lighting views are layout/visual simulations, not certified safety or rigging calculations.
