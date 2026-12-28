# Plezy Updater

**Plezy Updater installs [Plezy](https://github.com/edde746/plezy) on your Fire TV, Android TV or
Android phone. It then tells you when a new version is out, and you install it with the remote.**

Plezy is an app for watching your own media library from Plex, Jellyfin or Emby. If you did not get
Plezy from an app store, nothing on your TV keeps it up to date. Plezy Updater does that job.

<p align="center">
  <img src="docs/screenshots/tv-main.png" width="620" alt="Plezy Updater on a TV. It shows the message: Plezy is up to date.">
</p>

**[Download Plezy Updater](https://github.com/rorar/plezy-firetv-updater/releases/latest/download/plezy-updater.apk)**
· [Install it on a TV](#install-it-on-a-tv)
· [Install it on a phone](#install-it-on-a-phone)
· [Help](#if-something-goes-wrong)

## What it does

- **Installs Plezy** if you do not have it yet.
- **Looks for new versions** every 12 hours and after a restart. You can change how often.
- **Shows a notification** when a new version is out. You can read what changed before you install.
- **Keeps your Plezy data** when you update to a newer version.
- **Updates itself** from its own settings.

Nothing is installed without you. Your device asks you to confirm every install.

## Will it work on my device?

| Your device | Does it work? |
|---|---|
| Fire TV with **Fire OS 6** | Yes. Tested on the Fire TV Stick 4K from 2018. |
| Fire TV with **Fire OS 7 or newer** | It is built for this, but it was not tested on a real one. |
| Fire TV with **Vega OS** | **No.** These devices do not accept apps from outside the Amazon store. |
| Android TV or Google TV with Android 7.1 or newer | It is built for this, but it was not tested on a real one. |
| Android phone with Android 7.1 or newer | Yes. Tested on a phone with Android 15. |

**To check a Fire TV,** open **Settings → My Fire TV → About** and find **Software Version**. On a TV
with Fire TV built in, the middle step is called **Device & Software**.

- If it says **Fire OS 6** or a higher number, continue below.
- If it says only **OS** with a number that starts with 1 or 2, it is Vega OS. Three sticks have it:
  the Fire TV Stick 4K Select, the Fire TV Stick HD from 2026 and the third-generation Fire TV
  Stick 4K. AFTVnews keeps a
  [list of these devices](https://www.aftvnews.com/these-are-the-fire-tvs-that-dont-support-sideloading-or-downloader-due-to-vega-os-replacing-fire-os/).

**Did you get Plezy from an app store?** Then let the store update it. You do not need this app.

## Install it on a TV

You do this once. There are 6 steps. You need about 300 MB of free space, and Plezy Updater shows
your free space at the bottom of its screen. The menu names are those of a Fire TV stick or box. On a
TV with Fire TV built in, **My Fire TV** is called **Device & Software**. Android TVs use other names.

1. **Get the Downloader app.** Search for **Downloader** by AFTVnews in your TV's app store and
   install it. Do not open it yet. It is a free app that can fetch a file from a web address.

2. **Find the Developer Options.** Open **Settings → My Fire TV → Developer Options**. If you do not
   see that entry, open **About** in the same menu. Press OK on the first line seven times, then go
   back. The entry is there now.

3. **Allow the install.**
   - On Fire OS 6, switch on **Apps from Unknown Sources**.
   - On Fire OS 7 or newer, open **Install unknown apps** and switch on **Downloader**.

4. **Download Plezy Updater.** Open Downloader. If it asks for access to your files, choose
   **Allow**. Then enter this address:

   ```
   t1p.de/plezyupdater
   ```

   This short address leads to the newest Plezy Updater file on GitHub.

5. **Install it.** When the download is done, your TV asks if you want to install the app. Choose
   **Install**. On Fire OS 7 or newer, open **Settings → My Fire TV → Developer Options → Install
   unknown apps** again and switch on **Plezy Updater** too.

6. **Install Plezy.** Open **Plezy Updater** from your list of apps. Choose the first button. It says
   **Install** and the version number. After the download, confirm the install on the next screen.

Plezy Updater then asks if you want to open Plezy.

<sub>Steps 1 to 5 follow AFTVnews, the makers of Downloader. Their guides have pictures:
[find the Developer Options](https://www.aftvnews.com/how-to-find-show-unhide-reveal-developer-options-on-an-amazon-fire-tv-stick-fire-tv-cube-or-fire-tv-smart-tv/)
and [install an app with Downloader](https://www.aftvnews.com/sideload-apk-app-amazon-fire-tv-stick-lite-cube-edition-firestick-downloader/).</sub>

## Install it on a phone

1. On the phone, [download Plezy Updater](https://github.com/rorar/plezy-firetv-updater/releases/latest/download/plezy-updater.apk).
2. Open the downloaded file. If Android says that your browser may not install apps, allow it in the
   settings that Android offers.
3. Open **Plezy Updater** and tap the first button. It says **Install** and the version number.
4. Android asks the same question about Plezy Updater. Allow it, then confirm the install.

On Android 13 or newer, the app also asks if it may send notifications. Allow this if you want to
hear about new versions.

<p align="center">
  <img src="docs/screenshots/phone-main.png" width="220" alt="Plezy Updater on a phone. It shows the message: Plezy is up to date.">
  &nbsp;&nbsp;
  <img src="docs/screenshots/phone-notes.png" width="220" alt="The list of changes in a new Plezy version, with a button to install that version.">
</p>

## When a new version is out

1. Open the notification **Plezy … available**, or open Plezy Updater.
2. Choose **What's new** if you want to read the changes first.
3. Choose **Install** and confirm.

Plezy Updater can have a new version too. You get a separate notification for that. To check for
yourself, open **Settings → Update Plezy Updater…**.

## Settings you may want

| Setting | What it does |
|---|---|
| **Language** | English, German, French or Spanish. The app follows your device unless you choose one. |
| **Notifications** | Turns all notifications on or off. |
| **Updater update notices** | Turns off only the notifications about Plezy Updater itself. |
| **Check automatically** | Turns the regular check on or off. |
| **Edit check interval…** | Sets how often the app checks, from every hour to every 30 months. |
| **Allow older versions** | Adds a **Choose version…** button, so you can go back to an older Plezy. |
| **Uninstall Plezy…** | Removes Plezy from your device. |

> **Before you go back to an older version or uninstall Plezy:** both erase Plezy's servers, settings
> and downloads. Write down what you need to set up Plezy again. The app warns you before it starts.
>
> **Choose version…** also lists test versions of Plezy. They have **beta** in their name. Do not install
> one unless you want to test it: a 3.0 beta changes Plezy's data, and you cannot go back without
> setting up Plezy again. The normal **Install** button never offers a beta.

## If something goes wrong

| What you see | What to do |
|---|---|
| **Signer mismatch — refusing to install** | Your Plezy comes from another source, such as an app store. Update it there. To switch, uninstall Plezy and install it again with Plezy Updater. This erases Plezy's data. |
| **Not enough free space** | Free up about 300 MB, then try again. |
| **GitHub's hourly request limit is reached** | Wait until the time in the message, then try again. |
| **Blocked by Android** below **Notifications** | Choose **Open notification settings** and allow notifications. |
| **Your device refuses to install** | Repeat step 3 of the TV guide. On Fire OS 7 or newer, **Plezy Updater** needs its own switch. |
| **No notification** | The check only runs while the device is on. Open Plezy Updater and choose **Check for updates**. |

Still stuck? [Describe the problem here](https://github.com/rorar/plezy-firetv-updater/issues). You
need a free GitHub account. Name your device and the message that you see.

## Is it safe?

- **Plezy comes straight from its makers.** The app downloads it from Plezy's own page on GitHub, the
  site where Plezy is developed.
- **Every download is checked.** The app compares the digital signature of the download with the
  Plezy on your device. On a first install, it compares it with Plezy's known signature. If they
  differ, the app refuses to install.
- **You have the last word.** The app cannot install anything without your confirmation.
- **No account needed.** The app connects only to GitHub.

## For developers and the curious

The project also records how the app was built and tested, and what was measured on a real Fire TV
Stick. Start with the [technical overview](docs/12-technical-overview.md). It covers how to build the
app, the full list of features, all screenshots and an index of the documents. The automated tests are
described in [test/README.md](test/README.md).

## License

Plezy Updater is free to use, change and share under the [MIT License](LICENSE). The language flags in
the app come from [flag-icons](https://github.com/lipis/flag-icons), which is also under the MIT
License. Plezy itself is a separate project with its own license.

## Not affiliated

Not affiliated with edde746/Plezy, ImranR98/Obtainium or derFrisson/plezy-apks.
All trademarks belong to their owners. Numbers in the technical documents are measurements from one
device, not general claims.
