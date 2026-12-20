# Extra Gum - full project

Works in two ways:
A) Build the APK online with GitHub (no Android Studio needed) - see "Get the APK" below.
B) Open this folder in Android Studio (File > Open) and press Run.

## Get the APK on your phone (GitHub)
1. Make a free account at github.com, then click New repository. Name it extragum. Click Create repository.
2. On the new repository page click "uploading an existing file".
3. Open the unzipped ExtraGumFull folder on your PC. Select EVERYTHING inside it (including the hidden .github folder) and drag it into the GitHub page.
   If the .github folder does not upload: click Add file > Create new file, type  .github/workflows/build.yml  as the name, paste the contents of that file from this folder, and commit.
4. Click "Commit changes".
5. Click the "Actions" tab. A build called "Build APK" starts. Wait 3 to 6 minutes until you see a green check.
   (Red X? Open it, copy the error text and send it to me.)
6. Click the finished build, scroll to "Artifacts", download ExtraGum-APK (a zip).
7. Unzip it on your phone or send app-debug.apk to your phone.
8. Tap app-debug.apk and allow "Install from this source" if Android asks.

## On your friend's PC
Open the folder in Android Studio: File > Open > choose the ExtraGumFull folder. Wait for the Gradle sync, then Run.
