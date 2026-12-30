# Portrait Lab on Google Play

Checked 30 December 2026. Version 1.11 is a working sideload build. No store submission has been made.

## Your first steps

1. Check for an existing [Play Console account](https://play.google.com/console/). A new account costs US$25 once. Complete identity and contact verification. New personal accounts also require verification on a real Android device. [Registration](https://support.google.com/googleplay/android-developer/answer/6112435)
2. Decide who will be listed as publisher and which support email can be public. Review the public developer details before paying. For EU distribution, answer the trader status questions in Console.
3. If using a personal developer account created after 13 November 2023, line up at least 12 testers. They must stay opted into a closed test for 14 consecutive days before you can apply for production access. Collect feedback and document fixes. Approval is separate. [Testing rules](https://support.google.com/googleplay/android-developer/answer/14151465)

## Before uploading

- [ ] Keep 1.11 available. Prepare a separate release targeting [Android 16, API 36 or newer](https://support.google.com/googleplay/android-developer/answer/11926878?hl=en). Current target is 35. Build a signed [Android App Bundle](https://developer.android.com/guide/app-bundle) with a version code above all distributed builds.
- [ ] Before the first upload, decide whether existing installations need in-place Play updates. For those updates retain the package ID and original signing identity through [Play App Signing](https://developer.android.com/studio/publish/app-signing). Keep a separate upload key. Test updating without losing notes. Never commit keys or passwords.
- [ ] Explain both special accesses before requesting them. Show how to stop the session and revoke permissions. Narrow usage queries to OSRS where supported. Verify overlay behavior during login, permissions, app switching and screen lock. Test on a real Pixel with OSRS.
- [ ] Prepare the [foreground service declaration](https://support.google.com/googleplay/android-developer/answer/13392821?hl=en). Explain the user-started portrait session, why it cannot be deferred, and what breaks if interrupted. Record a demo showing start, controls, switching apps and stop. Google reviews special-use eligibility. Approval is uncertain.
- [ ] Publish a public privacy policy, link it in the app and listing, and complete [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469). Document recent app usage events, local notes, deletion, Wiki queries and WebView traffic. Verify what leaves the device before declaring data collection. [User data policy](https://support.google.com/googleplay/android-developer/answer/10144311)
- [ ] Prepare the listing, support email, 512 × 512 icon, 1024 × 500 feature graphic and at least two phone screenshots. Use artwork you have rights to and avoid implying Jagex endorsement. [Asset guide](https://support.google.com/googleplay/android-developer/answer/9866151)
- [ ] Complete content rating, ads, target audience and reviewer access instructions. Explain how to trigger the overlay with OSRS installed. Run internal testing, then the required closed test if applicable. Apply for production access and submit for review.

The private GitHub repository does not qualify as a publicly accessible privacy policy page.
