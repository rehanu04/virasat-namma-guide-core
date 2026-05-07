# Final Production Push: UI/UX Polish & Dynamic Audio Guide

This plan covers the final set of changes for the Virasat-Namma-Guide application, focusing on UI/UX improvements and the implementation of an AI-powered Audio Guide.

## User Review Required

> [!IMPORTANT]
> The backend changes are located in a sibling directory `Virasat-Namma-Guide-Backend` which is not part of the primary workspace but is accessible. 
> I will modify `main.py` in that directory as requested.

> [!NOTE]
> The "Persistent AI Bubble" will be implemented in `HomeHubScreen.kt`. If it needs to be visible across other screens like `Wayfinder` or `Passport`, I will ensure it's either in a common scaffold or added to those screens as well.

## Proposed Changes

### Backend (Sibling Project)

#### [MODIFY] [main.py](file:///C:/Users/rehan/AndroidProjects/Virasat-Namma-Guide-Backend/main.py)
- Update `/api/heritage/{site_id}` to use Gemini to generate `history_en` and `history_kn`.
- Ensure the prompt strictly requests a JSON structure with these fields.
- Update the response model to include these fields.

---

### Android App

#### [MODIFY] [Models.kt](file:///c:/Users/rehan/AndroidProjects/Virasat-Namma-Guide/app/src/main/java/com/masterrlabs/virasatnamma/data/model/Models.kt)
- Add `history_en` and `history_kn` fields to `HeritageSite` data class.
- Add `SiteHistoryResponse` for the new API endpoint.

#### [MODIFY] [VirasatApiService.kt](file:///c:/Users/rehan/AndroidProjects/Virasat-Namma-Guide/app/src/main/java/com/masterrlabs/virasatnamma/data/remote/VirasatApiService.kt)
- Add `getSiteHistory` method to fetch the bilingual history for a specific site.

#### [MODIFY] [Color.kt](file:///c:/Users/rehan/AndroidProjects/Virasat-Namma-Guide/app/src/main/java/com/masterrlabs/virasatnamma/ui/theme/Color.kt)
- Add `Terracotta` (#63462D) and `SnowWhite` (#F7F9F5) to the design system.

#### [MODIFY] [LoginScreen.kt](file:///c:/Users/rehan/AndroidProjects/Virasat-Namma-Guide/app/src/main/java/com/masterrlabs/virasatnamma/ui/screens/login/LoginScreen.kt)
- Fix readability by setting `textColor` and `focusedTextColor` to `Color.White`.
- Update label and placeholder colors to `SnowWhite`.

#### [MODIFY] [HomeHubScreen.kt](file:///c:/Users/rehan/AndroidProjects/Virasat-Namma-Guide/app/src/main/java/com/masterrlabs/virasatnamma/ui/screens/home/HomeHubScreen.kt)
- Wrap the main UI in a `Scaffold`.
- Add a `FloatingActionButton` (AI Bubble) with the `Chat` icon.
- Style the FAB with `Terracotta` and ensure it navigates to the Heritage Agent screen.

#### [MODIFY] [VoiceGuideScreen.kt](file:///c:/Users/rehan/AndroidProjects/Virasat-Namma-Guide/app/src/main/java/com/masterrlabs/virasatnamma/ui/screens/audio/VoiceGuideScreen.kt)
- Integrate `android.speech.tts.TextToSpeech`.
- Implement logic to fetch and narrate `history_en` or `history_kn`.
- Add "Speak" and "Stop" controls.

#### [MODIFY] [VirasatNavGraph.kt](file:///c:/Users/rehan/AndroidProjects/Virasat-Namma-Guide/app/src/main/java/com/masterrlabs/virasatnamma/ui/navigation/VirasatNavGraph.kt)
- Update the `VOICE_GUIDE` route to point to `VoiceGuideScreen` (replacing the placeholder `EchoChamberScreen`).

## Verification Plan

### Automated Tests
- Run `.\gradlew assembleDebug` to ensure the project builds successfully with the new changes.

### Manual Verification
- Verify the Login UI readability in the design preview/emulator.
- Verify the FAB appears on the Home screen and navigates correctly.
- Verify TTS functionality in the Voice Guide screen (requires emulator with TTS support or physical device).
- Verify Backend API returns the expected JSON structure using a tool like `curl` or Postman.

## Deployment
- `git add .`
- `git commit -m "Final UX Polish: Fixed Login UI, Added AI Bubble, Implemented TTS Audio Guide"`
- `git push origin main`
