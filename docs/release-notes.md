# BlindScan release notes

The newest version is at the top. Each version has its own heading, so you can jump between them with your screen reader's heading navigation.

## Version 0.5.3

A bug-fix release, from going through every part of the app.

- Ask a question now always answers from every page. Before, if you opened it while pages were still being read (after importing a PDF, for example), answers could come from only the pages that were done at that moment.
- Live mode is no longer silent when it's set to read with My screen reader but no screen reader is running. Android text to speech reads it instead.
- Batch scanning with Scan automatically when ready no longer captures the same page again and again. It waits for you to turn the page.
- Scan and ask no longer stays waiting after you leave the camera or turn on batch scanning, so a later scan isn't sent to Ask a question by surprise.
- Switching quickly between Live mode and Scan document no longer leaves the camera running in the background or closes the app if the camera is busy. If a picture can't be taken, you hear "Couldn't take the picture. Please try again." instead of the Scan button staying greyed out.
- If you said Don't allow to the camera twice, the Live mode and Scan document tabs now offer Open app settings, so you can turn the camera on.
- While an update downloads, your screen reader hears every 10 percent, instead of a constant stream of numbers.
- Hear a sample in Settings, Speech now uses the speech rate you just set, and is no longer silent right after you change the speech engine.
- Settings, Problems has a new Delete crash report button.
- Share text no longer fails on a very long document; the first part is shared and you're told to use Save to device as for all of it. A problem sharing now tells you, instead of doing nothing.
- A scan shared for testing keeps its report long enough for the app you shared it to to pick it up.

## Version 0.5.2

- Update notices now come as soon as a new version is out, not once a day: BlindScan checks when it starts and about every 15 minutes in the background, even when it isn't open.
- Settings, Updates now has a View release notes button, which opens the notes for the new version on their own screen, with Download and install update at the end. Tapping the update notification opens that screen.

## Version 0.5.1

- In-app updates, like SandFly. Settings now has an Updates group. Check for new updates checks right away, What's new shows the release notes for a new version, and Download and install update installs it, with Android asking you to confirm. Once a day BlindScan also checks by itself and sends a notification when there's a new version; tap it to read what's new and install. You can turn this off with Check for updates automatically. The first time BlindScan opens after this update, Android asks whether BlindScan may send notifications.

## Version 0.5.0

- Ask a question now answers questions about what the document is about, not just what's written on it, like what a late fee is. Those answers start with "This isn't in the document, but:". Questions about something else entirely aren't answered.
- Ask your next question at any time, even while an answer is coming. It's answered as soon as the one before is done.
- After a spoken question, BlindScan listens for your next one by itself once the answer has been read. Turn this off in Settings, Ask a question.
- New in Settings, Speech: choose the speech engine BlindScan uses, or keep the phone's own. Hear a sample to try it.
- The online AI now always names itself to the internet service in front of it, so it can't be turned away as an unknown app. Checked from outside, the way a phone asks.

## Version 0.4.1

- Better paragraph breaks on pages with lots of short, indented paragraphs, like letters and notices where each paragraph is one or two lines.

## Version 0.4.0

- Ask a question now works on every phone, with no account or key. BlindScan's online AI answers when the phone's built-in AI isn't available, including on rooted phones.
- For a one-page document, the online AI also looks at the photo, to catch words the camera misread. If the photo shows something different, you hear "Please check:" and what it shows.
- The cloud AI with your own key is gone; you don't need one any more.
- Settings, Ask a question: choose Automatic, BlindScan's online AI, or Phone's built-in AI only.

## Version 0.3.2

- Fixed: pages held upside down were sometimes read as gibberish instead of being turned the right way round. BlindScan now reads a few lines both ways round and keeps whichever makes sense, which works far better on small print.

## Version 0.3.1

- Ask a question is now in Document actions, and in TalkBack's Actions on every paragraph, as well as the button at the bottom right.
- Ask about several pages: after batch scanning, press Ask about pages to go straight to questions about all of them. Questions cover every page of any document.
- If pages are still being read when you ask, BlindScan tells you and lets you ask as soon as they're done.
- Coming back from Ask a question no longer starts reading the document again from the beginning.

## Version 0.3.0

- New: Ask a question. Once you've scanned something, an Ask a question button sits at the bottom right of every screen. Type or say your question about the document.
- New: Scan and ask a question, on the Scan document screen. It positions and takes the picture as usual, then goes straight to your question instead of reading the page aloud.
- Every answer is checked against the page: you hear the exact words it's based on, and if they can't be found in the scanned text you hear that, instead of a guess.
- Answers come from the phone's built-in AI where the phone has it, free and private. Optionally, turn on a cloud AI, Anthropic Claude or Google Gemini, with your own key, in Settings, Ask a question.
- BlindScan now has internet permission, used only by that optional cloud AI.

## Version 0.2.13

- New: a full user guide. It's on the Help tab, and the Open user guide in browser button at the very top opens it in Chrome or your usual browser.
- New: Open release notes in browser, also at the very top of the Help tab, opens this list of changes.
- The guide and these notes are kept up to date with every new version.

## Version 0.2.12

- Big captions under photos are no longer marked as headings. Big type only counts as a heading when its text follows close below it.

## Version 0.2.11

- Fixed scans sometimes coming back with "No text found", and a crash, while a page was still being read.
- If arranging a page into paragraphs ever goes wrong, every line that was read is still given to you.

## Version 0.2.9

- Headlines in big type, and titles printed right over their text, become real headings you can jump between with your screen reader.
- Saved Word, PDF, web page, Markdown and e-book files keep those headings.
- Help brought up to date.

## Version 0.2.8

- Faster reading, and speech starts sooner.
- With the light on, BlindScan quickly checks whether the photo with the light or without it shows more text, then reads only that one, speaking as it goes.
- New: Save to device as plain text, Word, PDF, web page, Markdown or e-book.

## Version 0.2.7

- Settings are grouped: choose a group to see its settings.
- A Navigate up button at the top left of every screen except Live mode.
- With your screen reader, each part of a page is spoken as soon as it's recognised.
- New: Import image or PDF, and share or open pictures and PDFs with BlindScan from other apps.

## Version 0.2.6

- Timelines: each year is read just before its entry.
- An article beside a photo is no longer mixed up with writing in the photo.

## Version 0.2.5

- Better paragraphs and columns across many kinds of page: letters, sidebars, maps, picture labels and tables.

## Version 0.2.4

- Columns are read one at a time and never joined across the gap.
- Big decorative first letters are joined back onto their word. Headlines stay with the main text; picture labels, captions and page numbers are read last.
- With the light on, a second photo is taken with the light off, in case the light glared on shiny paper.

## Version 0.2.3

- Pages are read in proper layout order: top to bottom, columns left to right.
- Each unsure line is read a second way and the more confident reading wins.
- If pressing Scan knocks the page out of view or tips the phone, BlindScan tells you how to fix it before taking the picture.

## Version 0.2.2

- Text comes out as natural, flowing paragraphs, with hyphenated words put back together.
- Tilted pages no longer mix up lines.
- Positioning prompts no longer pile up.
- Steady capture: BlindScan waits for a still moment, and retakes the picture if your hand moved.

## Version 0.2.1

- Fixed a crash when scanning.
- Calmer positioning prompts: one movement at a time, with time to act.
- If BlindScan closes unexpectedly, you can share the crash report from Settings.
- Updates now install over the old version.

## Version 0.2.0

- Faster reading.
- Unclear words are corrected with an English dictionary. Numbers are never changed.
- New: batch scanning, Add another page, press the Scan document tab again to start fresh, and Share scan for testing.

## Version 0.1.0

- The first version: Live mode, Scan document with spoken positioning prompts, reading with your screen reader or with DVR controls, Document actions, and volume buttons to take the picture.
