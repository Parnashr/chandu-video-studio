# Chandu Video Studio

A mobile-first video editing app project. The first release targets Android; iOS is a later phase.

## Product goal
Create an approachable, offline-first video editor with a professional multi-track timeline, reliable export, and optional AI-assisted tools. The app must not promise paid/cloud AI features as free or require an account for basic editing.

## Initial technical direction
- Android: Kotlin + Jetpack Compose.
- Playback and media handling: AndroidX Media3 (ExoPlayer and Transformer).
- Local projects and preferences: Room + DataStore.
- Background exports and cleanup: WorkManager.
- File access: Android Storage Access Framework / Photo Picker; do not request broad storage access unless essential.
- Architecture: modular, testable, offline-first; keep media processing behind interfaces so an iOS implementation can be added later.
- Build: Gradle + GitHub Actions to produce a debug APK artifact. Signing/release publishing must use owner-provided secrets; never commit signing keys or API keys.

## Feature roadmap

### Phase 1 — usable editor foundation
- Import video, photo, and audio from device.
- Project gallery; create, rename, duplicate, delete projects.
- Preview player with play/pause, seek, aspect ratio fit/fill.
- Single video timeline with trim, split, reorder, delete, and crop.
- Add music/audio, mute original audio, volume control, fade in/out.
- Text/title overlays with font, color, size, position, duration.
- Basic transitions and filters/effects where supported.
- Canvas ratios: 9:16, 16:9, 1:1, 4:5, 4:3, custom.
- Export resolution/frame rate/quality choices, progress, cancel, and save/share.
- Autosave and recovery after app closes; clear permission and storage errors.
- No watermark on locally exported user projects.

### Phase 2 — creator tools
- Multi-layer video, image, text, sticker, and audio tracks.
- Keyframes for position, scale, rotation, opacity, and volume.
- Speed control, reverse, freeze frame, picture-in-picture, chroma key.
- Voice-over recording, audio extraction, noise reduction, equalizer.
- Subtitles/captions editor, SRT import/export, Telugu and other Indian-script font support.
- Transitions, LUT/filter packs, overlays, stickers, templates.
- Thumbnail/cover editor and social export presets.

### Phase 3 — AI and advanced tools (online or on-device depending on feasibility)
- Auto captions and translation; AI background removal; subject cutout.
- Smart silence removal, beat markers, scene detection, auto-reframe.
- Text-to-speech and voice-over helpers.
- AI script/storyboard and prompt-based edit suggestions.
- Clearly label online services, usage limits, privacy, and any future costs. Basic editing must continue offline.

### Phase 4 — iOS
- Reuse product design and project format.
- Implement a native iOS media pipeline; do not assume Android media APIs work on iOS.

## UX requirements
- Simple English by default, with Telugu language support and clear icons.
- Large touch targets and beginner-friendly step-by-step first-run guide.
- Dark editing workspace; accessible contrast; undo/redo.
- Warn before destructive actions; autosave; handle low storage and unsupported codecs gracefully.
- Test on mid-range Android phones and memory-constrained devices.

## Privacy and safety
- Process media on-device by default.
- Never upload user videos without clear consent.
- Do not collect contacts, location, or unrelated personal data.
- Keep API keys and signing credentials out of source control.
- Use only assets/fonts/music with licenses permitting app distribution; provide a license/attribution register.

## Delivery milestones
1. App shell, navigation, media picker, playback.
2. Timeline editing and project persistence.
3. Export pipeline and share/save flow.
4. Text, audio, crop, filters, transitions.
5. QA, accessibility, performance, release signing.
6. Advanced tools and iOS port.

## Definition of done for the first usable build
A user can import a clip, preview it, trim/split it, add a title and music, choose an aspect ratio, export a playable video to their device, and reopen the project without losing edits.

## Important scope note
A professional editor is a substantial project. Features will be delivered in tested phases; the roadmap is not a claim that every feature is already implemented.
