# Changelog

Newest changes first. Version 1.5.6 is the current release.

## 1.5.6
- Added: clipping masks, and a second finger to draw freely while snapping is on.
- Changed: the canvas is now white.

## 1.5.5
- Added: automatic Drive sync after edits and when the app is opened or left.
- Added: a full profile page, sign out, and an animated intro with Replay intro under Help.
- Changed: Help and Settings float under their buttons and share one tile style.
- Fixed: slider fill, toggle colors, tap highlights, total runtime and last synced text.

## 1.5 (profile, polish and cleanup)
- Cleaned up: removed Simple and Animation modes, which could not be reached because AppMode.from always returns Animatic. That deletes SimpleChrome.kt, AnimationChrome.kt, their tours and the branches in EditorScreen.kt, plus PillSlider, ModeTag, ModeButton, the slider bubble colors, the empty onDraw hook and AppMode.newPanelFrames.
- Changed: the README and Export text no longer mention outside tools or formats. The WishyClip attribution and the notices in its four adapted files are unchanged.

- Added: a photo editor opens after you pick a profile picture. Drag and pinch inside a round frame, rotate, flip, and adjust brightness, contrast and saturation before the photo is saved.
- Added: Save changes, and changing or removing the profile photo, now sync to Drive straight away when Drive is connected and Auto sync is on.
- Changed: the profile Edit fields are labeled boxes with a blue border while typing, and Save changes is a filled button once there is something to save. The card scrolls to the fields when Edit profile opens.
- Changed: the bio now sits centered under the name, replacing the Joined date and the About section.
- Changed: Home sheets are wider (8dp side margins, up to 520dp) and the page behind them is dimmed a little. The bottom bar stays bright.
- Cleaned up: removed 17 unused functions and properties (old profile setters, Segmented, IconRow, GridTab, StartTile, HeaderButton, AssetTile and others) and 40 unused imports. Reworded the NOTICE file and the Export text so they only describe PreViz and the WishyClip parts.

- Changed: the shot inspector's Transition and Camera move buttons now show their names (Cut, Dissolve, Static, Pan, Zoom, Tilt, Frame) under each icon instead of only on press and hold. The chips are taller (58dp, 54dp on phones) for an easier tap, and the selected one is bold.

- Added: a Blue theme, picked beside Classic and Monochrome in Settings, Theme. It has navy surfaces and tints every slider blue: a navy track, a vivid blue fill, a pale blue knob with a deep blue icon, white numbers and a blue value bubble. That covers the size and opacity pills, the Drawing Settings sliders and the card sliders. The selected tool highlight, switches, hairlines and the tab pills follow. Classic keeps its original muted slider look.
- Changed: slider, track and highlight colors now come from one set of names in StyleKit.kt (SliderTrack, SliderFill, SliderKnob and so on), so a style can recolor them all in one place.

- Changed: New is now a round button beside the bottom bar. The bar holds Learn, Boards and Settings. Tapping New turns the + into an X, dims the page and the bar, and pops up Blank storyboard, Import images, From audio and Open file one after another from the button upwards. Tapping the dimmed area, the X or Back closes it.
- Added: Import images builds a storyboard from photos you pick, one shot per image.
- Changed: Blank storyboard goes straight to the layout page, and Back from there closes it.

- Changed: Basic tips and FAQ now use the same look as Create storyboard. Each topic is a compact list row with a 20dp icon and a 13sp label inside one rounded block with hairlines, and it opens in place to show its text in smaller muted type. The large bordered cards, coloured icon badges and 15sp titles are gone. Quick start and Gestures use the same rounded block with 13sp titles, and the hint reads "Tap a topic to read more".

- Removed: the Activity grid (twelve month review) from the Profile page.
- Added: a short bio (up to 160 characters). It shows under About on the Profile page, is edited from Edit profile with a character count, and syncs with your name and photo. Save name is now Save changes.
- Changed: Cloud sync wording. The explanation is split into two short notes, and "Sync when the app opens" is now "Sync on launch".

- Changed: the Profile page has a new layout. A large round avatar with a camera badge, the name, and a Joined date sit on top, followed by four stat cards (Storyboards, Shots, Total runtime, Days active). Under them is an Activity grid, a twelve month review with one row per month and one square per day, shaded by how much you edited that day and outlined in yellow for today. Recent storyboards lists your five latest with their length on the right. Photo and name editing moved behind an Edit profile row.
- Added: PreViz now counts the days you edit a storyboard (ActivityLog in Profile.kt, kept on the device only). The grid fills from this update onward.
- Changed: Settings (the menu button) now uses the Shapes and more look. It is a compact card with a 16sp title, a Back arrow beside the title on sub pages and a Close button, rounded list blocks with 38dp icon rows and hairlines, and small switches. The main page is short enough to fit without scrolling on most screens: View (Flip H, Flip V, Reset, Zen) is one row of four, then Onion skin, Global pressure and Drawing settings, then Export and share, Save, Project structure and Artwork playback, then Layout and help and Back to home.
- Changed: the long list of Export and Share options moved to its own Export and share page (Export, Export JPEG, Export PNG, then Share JPEG, PNG, PDF and project .PVF), so the main Settings page is no longer cut off at the bottom.
- Changed: Layout and help, Workspace and Toolbar tools use the same list look, each with its own icon (no icon is shared with Drawing settings any more), and Show all is now a Show all tools row. The Toolbar tools note now says the tools are hidden from the toolbar.
- Changed: the add brushes dropdown and the Finger touch, Two-finger tap and Three-finger tap dropdowns in Drawing Settings now open as small Shapes and more style cards with icon rows and a tick on the chosen option.
- Changed: Home sheets follow the same look. Create storyboard (Blank storyboard, From audio, Open file), Help, Settings, Theme, Clean up, About, Cloud sync and Profile now use a compact card with a 16sp title, a Back arrow beside it, rounded list blocks with 40dp icon rows, hints on the right (current theme, version, last synced) and small switches. The big tiles, icon squares and 54dp buttons are gone, and the card is a little narrower on tablets.
- Changed: the storyboard Options menu on Home (Rename, Delete) is a small card titled with the storyboard name, with icon rows.
- Changed: the Profile page uses list rows for Add or Change photo, Remove photo, Save name and Cloud sync, with a smaller avatar and compact stat cards.
- Added: ListKit.kt holds the shared helpers (MenuSwitchRow, MenuSegmentRow, ListPopup for the editor and PalGroup, PalRow, PalSwitchRow, PalTitle, PalPopup for Home). ListRow can now show a hint and an arrow.

- Changed: the Animatic tour now covers every part of the screen in portrait and landscape (shots, preview, drawing tools, size and opacity, undo, layers and menu, shot details, timeline and sound, gestures, modes and Drawing Settings). The tool rail and the size and opacity pill are highlighted, portrait steps use their own wording, and the tip card moves to the opposite side of the screen from whatever it highlights.
- Changed: the Brush Studio preview now follows the sliders live. It is drawn off the main thread and only the newest change is kept while you drag, so it stays smooth; scatter and variation no longer shimmer between redraws; and strokes you draw on the pad by hand are redrawn with every change instead of freezing the preview. The Light pad button keeps your strokes, and the pad buttons clear the gesture bar.
- Changed: the layer blend mode picker is a small card (title, three-column grid ordered by type, current mode highlighted) instead of a tall list that covered the Layers card.
- Changed: the Layers card uses the same list look as Shapes and more: a 16sp title, one rounded block per group (Scene layers, Panel layers) with 38dp rows and hairlines, the active layer highlighted, opacity and blend in their own block, and the action icons show their name on hold or tap.
- Changed: tapping an icon now flashes its name for about a second (holding still shows it for as long as you hold), so you can see which tool you picked.
- Changed: Drawing Settings icons now match their labels (brush, pen, hand, 2 and 3 for the tap gestures, waves for the stabilizer, target for tolerance) and no icon is used twice.
- Changed: Drawing Settings now uses the same look as Shapes and more: a compact card with the Back arrow beside the title, one rounded list block per section with an icon on every row, hairlines between rows, smaller switches and sliders, and Reset view, Zen mode and Reset drawing settings as list rows. The ? still shows descriptions.
- Changed: Drawing Settings has a Back arrow in the header, where the reset icon used to be, that returns to the menu. Reset drawing settings is now a button at the bottom of the card.
- Changed: the Lasso card names its two modes. Fill and Erase now each show their icon with the name written upright under it, the same way the sliders write theirs. Erase uses the same eraser drawing as the Eraser tool instead of a backspace key, and the card is a little taller to fit the names.
- Changed: Brush Studio. The settings that need a stamped tip (Spacing, Spacing variation, Scatter, Size variation, Angle, Turn with the stroke, Flow, Opacity variation) are now explained once in a short note above the list instead of under every row, and the note has a Turn on button that switches Stamped round tip on in one tap. The screen now keeps clear of the gesture bar, so the Light pad, Sample and Clear buttons and the hint under the pad are no longer cut off.
- Changed: the docked Color card no longer has a close (X) button. It now behaves like the tool cards: tap the Color button to open it and tap it again to close it, and tapping another tool still replaces it. The picked color goes to Recents when it closes. The full screen picker on phones keeps its Close button.
- Changed: the Filters card puts the Apply tick in its title row, in the same place for every filter, and opens the picked filter's sliders right under its row instead of at the bottom of the card. Apply shows dimmed until a filter is picked, and filters with no setting (Black & White, Invert) open no slider.
- Changed: licence compliance for the adapted WishyClip files. Added the Apache 2.0 LICENSE file, put the full copyright and licence header with a modified-file statement on Mp4Encoder, AudioMixer, BrushFormats and BrushArchives, and rewrote NOTICE to cover adapted code, libraries, design credit and trademark wording.
- Added: Brush Studio has a drawing pad. Draw on it with a finger or stylus to try the brush with the same engine the canvas uses; Sample redraws the pen-press wave, Clear empties the pad, and Light pad or Dark pad changes its background.

- Changed: brush QR codes and brush text files now carry the Brush Studio settings (spacing, angle, turn with the stroke, scatter, size variation, flow, stamped round tip, taper, variation and pen settings). Only settings that differ from the default are included, so codes stay small. A tip taken from a file still cannot be carried.

- Added: Brush Studio. Tap the sliders icon in the Brushes card to tune a brush on its own screen with a live preview drawn by the real stroke engine. Four tabs: Stroke (spacing, spacing variation, scatter, start taper), Tip (stamped round tip, edge hardness, size variation, angle, turn with the stroke, paper grain), Paint (size, opacity, flow, opacity variation) and Pen (how much pressure changes size, and its curve). Done saves a built-in or library brush as a new brush in My brushes and updates your own brushes in place; Cancel changes nothing. Settings that only act on stamped tips are locked until the brush has one.

- Changed: Fill and Lasso cards follow the new layout. Fill: the Active layer only switch on top, then three tall capsule sliders (tolerance, extend edges, opacity) side by side. Lasso: Fill / Erase stacked on the left and one tall opacity capsule on the right. The hint text is gone.

- Changed: brush size and opacity are one slim upright pill, stacked like the horizontal pill turned a quarter turn: opacity on top, size below, each filling upward, with its value inside. It shares the free height so it fits small screens.

- Changed: the Assets card uses the Shapes and more list look. One compact row per stickman pose or imported picture, with a small thumbnail, the name and (for pictures) a remove button, in a card as wide as the other tool cards.

- Removed: Magic paint bucket from the Shapes and more list. Fill is on the toolbar.

- Added: tools opened from Shapes and more (Magic paint bucket, Shape, Gradient, Symmetry, Guidelines, Light table, Assets) show a Back arrow in their card that returns to the Shapes and more list. Cards opened from the toolbar have no arrow.

- Changed: Selection, Filters, Shape, Gradient, Guidelines, Symmetry, Light table and Perspective grid cards now use the same list look as Shapes and more: compact rows with an icon and a label, the chosen row highlighted with a tick, switches and sliders in matching blocks. Brushes, Lasso, Color and Fill are unchanged.

- Changed: the Fill and Lasso cards are compact. Their sliders stand upright (same pill look as brush size and opacity) in a short, narrow card, with the switch and a one-line hint beside them.

- Removed: the Back arrow button at the top-left of every tool card (Shapes and more, brushes, fill, and so on). Close a card by tapping its toolbar button again, or by tapping empty space outside it.

- Removed: the Start block (New storyboard, Open file, From audio tiles) on the wide Home screen. New, Open file and From audio stay in the bottom bar and the New sheet.

- Added: shapes, images and other transforms now snap while you move or resize them. Their left, right and middle land on the frame's left edge, right edge and vertical centre, and their top, bottom and middle on the top edge, bottom edge and horizontal centre, with a pink dashed guide line while snapped.

- Changed: on tablets and landscape the Shot and Show/hide timeline buttons moved from the right rail into the top bar (left of undo / redo), and the rail is gone. Brush size and opacity are one upright pill (the horizontal pill turned vertical, same look) beside the Shot panel, or at the right edge when the panel is closed.

- Fixed: Merge to next frame now combines the two frames into one. The frame you merged is removed instead of being left behind.

- Removed: the shot length button (stopwatch) in the bottom action row, the "Adjust selected" / "Adjust all panels" card it opened, and the help and sample text that pointed to it.

- Fixed: on tablets and landscape the sample preview and Tips now sit in the right column beside the start card (the right column was empty); portrait still stacks them under the card.

- Added: the empty Home screen now fills the right side on tablets (stacked below on phones) with a live looping preview of the sample animatic (three shots, captions and a blue camera frame; tap to open the sample) and a Tips card that cycles through short tips every few seconds, with dots to jump between them.

- Changed: the empty Home card no longer has the Create storyboard button or the Try a sample project link (New is already in the bottom bar). The three steps stay tappable: step 1 starts a storyboard, steps 2 and 3 open the sample.

- Changed: Undo and Redo are now global. One history covers drawing strokes and changes to the project (adding or deleting a frame, audio tracks and clips, reordering, durations), in the order they happened, so an accidental + frame or audio track can be undone and redone. The top bar buttons, the pie menu and the canvas gestures all use it.

- Changed: tool cards now open level with the rail button they belong to (Brush library beside Brush, Filters beside Filters, Shapes and more beside its plus, the color picker beside the color dot) and stay fully on screen, instead of all sitting in the middle of the left side.

- Fixed: BrushPanel.kt build error (missing fillMaxHeight import).

- Changed: Navigator and Reference are now free-floating windows. Drag their title row to move them anywhere over the canvas; they no longer share the dock slot with the tool cards, so opening one never covers or closes the other. Closing a window puts it back at its starting place.

- Fixed: tool cards no longer overlap or hide behind each other. Opening the color picker, Shapes and more, Assets, Navigator or a reference picture first clears any other card in the dock slot, and tapping a tool also dismisses Settings. The tool cards (including Brush) now rank above the Navigator and Reference windows, which wait underneath instead of covering the new card.

- Changed: tapping any tool while the color picker is open closes the picker and shows that tool at once, so the Brush card (or the tool's own card) appears on the first tap instead of the second. The color you were on is kept in Recent. On tablets the docked color picker is now the same width as the other tool cards (280dp).

- Changed: every tool card (Shapes and more, Filters, Selection, Fill, Lasso, Shape, Gradient, Guidelines, Perspective grid, Symmetry, Light table, Reference, quick Brush) now shares one width, ToolCardWidth (280dp). Cards now actually honour that width. Selection's six mode icons sit in two rows of three to fit.

- Changed: the Shapes and more card is now the same width as the Filters card (280dp) and lists its tools as one compact vertical list (icon and name per row) instead of a wide grid of tiles, so nothing is cut off at the edge.

- Changed: the brush panel is now a compact Brush library card. Families (My brushes, Sketching, Inking, Markers, Painting, Airbrushing, Charcoals) run down the left, and the brushes of a family are listed on the right with a stroke sample, the picked one lit blue. Size and opacity sliders are gone from it (they are in the top bar). Library brushes you do not have yet show a plus and are added and picked when tapped. The plus button in the header scans a QR code or imports a brush file, and Share and Remove sit beside it.

- Fixed: on tablets and landscape the Layers card opens on the Layers button in the top pill, so its close X sits exactly where you tapped.

- Changed: the timeline toggle in the right pill now folds the bottom dock down to its transport and action row instead of removing it, so the shot actions and record stay in the same place.

- Changed: the right rail is just a short pill with Shot and the timeline toggle. The shot actions no longer appear there, even with the timeline hidden (show the timeline to use them).

- Fixed: after a cloud sync the screen now updates by itself. The Drive card, the cloud badge, the sync button label and the Last synced time follow the connection and sync result straight away, and thumbnails are reloaded after a sync, so you no longer need to restart the app.

- Changed: the cloud button on Home is gone. Cloud sync now lives on the Profile page (tap the person button), under your name and photo, and a small cloud on the person button shows when Google Drive is connected.

- Added: the empty Home screen has a Create storyboard button inside the card, a Try a sample project link (three shots with captions and camera moves that you can play and edit), and its three steps are tappable.

- Changed: on tablets and landscape the options button and the select panels button left the shot strip. Options now starts the dock row, the shot actions (which include Select several) follow, then the full timeline toggle, and the record button is last at the right edge.

- Changed: on tablets and landscape the Layers button sits in the top pill where Export was, and the right rail only has Shot and the timeline toggle. The share options (JPEG, PNG, PDF, .PVF) moved into the Menu under Project.

## PreViz Animatic 1.5 (dock actions)

- Changed: on tablets and landscape the shot actions (add, duplicate, move, merge, select, times, delete) moved from the right rail into the bottom dock row, next to the record button. Select several now swaps that whole row for its actions (Select all, Change length, Duplicate, Delete, Done) until Done. With the timeline hidden they stay in the rail.

## PreViz Animatic 1.5 (audio browser and cloud sync)

- Changed: deleting a storyboard from Home now asks first. When Google Drive is connected, the message says the storyboard will also leave Google Drive and your other devices at their next sync.

- Fixed: when two devices edit the same project before syncing, the newer edit still wins, but the older one is no longer lost. It is kept as a new storyboard named after the project with (conflict) added, and it syncs to your other devices like any other project. PreViz notes the edit time each project had at its last sync, so this only triggers when both sides really changed.

- Added: a profile. The person button is back on Home, left of the cloud button, and shows your photo, the first letter of your name, or a plain person icon. It opens a Profile sheet where you set a name, pick a photo from your gallery (it is cropped square and shrunk to 256 pixels), and see your storyboard, shot and runtime counts. The name and photo ride along with cloud sync in one small file in the hidden Drive folder, so they appear on your other devices at their next sync. The newest change wins.

- Fixed: deleting a project now removes it from the cloud too. Deleting leaves a small marker in the hidden Drive folder, and the next sync on every other device removes that project as well. If a project was edited after it was deleted somewhere else, the edit wins and the project comes back. Undoing a delete before the next sync cancels it.
- Added: cloud sync runs by itself once when the app opens, as long as Google Drive was connected before. It stays silent when Google needs to show a sign in screen. A new Sync when the app opens switch on the cloud sync page turns it off, and the page shows when the last sync finished.
- Changed: only one sync runs at a time, so an automatic sync and a tap on Sync now cannot overlap.
- Added: cloud sync. The cloud button at the top right of Home (it replaces the person button) opens a page that signs in with Google and syncs every project with a hidden folder in your own Google Drive. Each project is one .PVF file and the newest edit wins. Projects that only exist in the cloud are downloaded. An Include audio switch decides if audio goes up too.
- Changed: the Liquid glass style is gone and a Monochrome style takes its place. It uses black, white and gray only for panels, buttons, outlines, selections and canvas tools. Scene colors stay as they are. A saved Liquid glass choice falls back to Classic.
- Changed: removed the reader for another app's brush QR codes and every mention of other apps in the code, texts and notes. PreViz brush QR codes, brush file import and cloud sync are unchanged. NOTICE now lists every third party part, and the About page has an Open source card.
- Cleaned up: removed about 60 unused declarations (old dialogs, panels, helpers) and 136 unused imports. Patterns for reading .kpp brush presets are built once instead of on every read. Imported files that cannot be opened now fail with a clear message instead of a crash. Selection and erase code no longer force unwraps.
- Optimised: the release build now shrinks code and resources (R8), which makes the APK smaller.
- Permissions: microphone and camera are asked with a short explanation first, then the system prompt, then a Settings shortcut if refused. Photo and file picking uses the system pickers, which need no permission. The manifest now marks the microphone as optional hardware too.
- Fixed: build warnings. Undo, Redo, Merge and Backspace icons use the AutoMirrored versions, the brush file reader uses Char.code, and the MP4 encoder no longer null checks its muxer. The edge to edge warning is left alone: the app already draws edge to edge and pads for the bars itself.
- Changed: the audio scratchpad pop up is gone. Holding the red mic button records straight onto the timeline. The armed track shows a dashed red REC marker at the playhead, while recording a red clip grows with a live waveform and the playhead follows it, and the finished take lands on that track. Tap an AUDIO label or lane to choose the track.
- Added: an audio browser with no background in the empty space under the Editor tab tracks. Import audio files or a whole folder, press and hold a file and drag it onto any track. A ghost clip and a floating chip show where it will drop, and it snaps to shot starts when Snap is on.
- Fixed: clips that share one audio file no longer break the .PVF export.
- Changed: every swap of the bottom action row now slides out as well as in, on all three pages. The Timeline and Editor pages used to cut straight to the panel actions and back; they now slide like the Shot page (options from the left, panel and select actions from the right, and the leaving row goes the opposite way). The tiles of a leaving row also shrink and fade.
- Changed: on phones in Animatic mode the select mode bar (Select all, Change length, Duplicate, Delete, Done) no longer floats over the play row. Its actions use the same bottom action row as the panel actions and the timeline options: same tiles, same spot and the same pop in. The count of picked panels is a small number on the first tile, Done is lit blue, and tapping outside no longer ends select mode (tap Done). Tablets and landscape keep the floating bar.
- Changed: the Editor page timeline options row is built like the Shot page's action row. Beat, Hold and Aspect ratio are removed from it (Aspect did nothing), so Snap, Move later, Audio, Safe areas, Captions and Onion skin now fit the row without sideways scrolling. The tiles fill the row, pop in one after the other with a small bounce, dip when pressed, and still slide in and out with the action row. Lit tiles are on; hold a tile for its name.
- Changed: on phones the Settings menu and Drawing Settings open on the right, on top of the Menu button that opened them, so the close X sits exactly where you tapped (the same as the Layers sheet). They no longer sit under the top tool bar.
- Changed: the brush size and opacity preview dot no longer sits on a paper disc. Only the dot shows, with a thin light ring so it stays readable. It is also cheaper to draw (two circles instead of four).
- Fixed: on the Shot page (portrait) the canvas stayed empty and only showed while playing. The Shot and Editor pages no longer shift the picture with a hidden vertical offset; the canvas view is now exactly as tall as the picture (or the free space if that is less) and sits at the top of its slot, so a leftover offset from the free Timeline page cannot push the picture out of view. Landscape also resets the offset.
- Changed: playback uses less work per frame. The inline player no longer rebuilds the shot start list, total length and picture signature on every frame, and the full screen player caches its signature.

## PreViz Animatic 1.4 (docked sheets)

- Changed: on phones Drawing Settings opens in the same spot and width as the Settings menu and the Fill panel, just under the top tool bar, instead of as a full height sheet. Layout and help, Workspace and Toolbar tools are pages inside the Settings menu, so they use the same size.
- Changed: on the Shot page the panel actions (add, duplicate, move, merge, select, times, delete) now open in the bottom action row instead of above the SHOTS list. Tapping the Shot menu button slides them in from the right and the Undo, Redo, Add, Duplicate row slides out to the left. Tapping outside the row slides them back. The Editor page options button works the same way with the timeline options.
- Changed: the timeline options button (the sliders icon beside the shot strip) no longer opens a popup grid. The options (Snap, Move later, Audio, Beat, Hold, Aspect, Safe areas, Captions, Onion skin) now slide in from the left as one row of icons in place of the Undo, Redo, Add, Duplicate and Delete row, which slides out to the right. Tap the button again to slide them back. Lit icons are on, and holding an icon shows its name. Audio, Beat and Hold close the row after running.
- Changed: on phones the Settings menu (and Drawing Settings) open in the same spot and width as the Fill panel, just under the top tool bar, instead of covering the whole top bar. The back button and shot title stay visible, and the close X is in the menu header.
- Changed: panels are less round. Docked cards and sheets (Layers, Brush, Drawing Settings, Settings, the bottom dock) use a 14dp corner, and the rows, groups and buttons inside them use 8 to 10dp instead of full pills (layer rows, the blend mode dropdown, the action groups, the close button).
- Changed: on phones the color picker and the More tools card now open in exactly the same spot and width as the Fill panel (and the other docked tool cards): just under the top tool bar, tucked against the Layers button.
- Changed: the Share PreViz button moved from the Home header into the About PreViz sheet, at the right of the title. The Home header now has a person (account) button in its place. It does nothing yet.
- New: press and hold any icon button to see its name in a small bubble above it (for example Undo). Let go and it fades away. Holding only shows the name and does not run the button; a normal tap works as before. If there is no room above, the bubble shows below the icon.
- Changed: on the Shot page, Transition and Camera move now share one row. Each keeps its small label above its icons, split by a thin divider, and the Edit camera button sits at the end of the row. The Start, End and Perform buttons only appear below the row while you are editing the camera.
- Changed: the canvas now behaves differently per page in Animatic mode. Timeline: free. The canvas view is the whole screen behind the bars, so you can draw anywhere and move, zoom and turn the picture wherever you like without it being cut off at the bottom edge. Shot and Editor: fixed. The picture sits in the same place on both pages and cannot be moved, zoomed or turned there. The Timeline's own position and zoom are kept and come back when you return to it.
- Fixed: the Timeline page action row had a lightbulb (onion skin) where Duplicate shot belongs. It is Undo, Redo, Add, Duplicate and Delete again, the same as the Shot and Editor pages. Onion skin is still in the timeline options menu.
- Changed: in Animatic mode the color picker is now compact and sits in the same place as the More tools popup: just under the top tool bar, with the same left and right edges, corners and look, and clear of the Layers and menu buttons. The Color title row is gone. The preview, hex field, Pick from canvas and Close share one row, the color square and hue ribbon are shorter, shades are one thin row, harmony colors are one row without names, and swatches and recent colors are one scrolling row. It is about half the height it was.
- Changed: the Shot page no longer has the Duration controls (minus, plus, -1f, +1f and the frame count). Set a shot's length by dragging its edges in the timeline. The selected shot's duration now shows as a small badge at the right of the SHOTS row, in the same look as the time on each shot.
- Fixed: in the full timeline (Editor page) a shot lost its name and time when you trimmed it short, because the label only showed on wide shots. Short shots now fill with the picture and show a small number and time label on it (for example 3 · 1.0s). A selected shot keeps the label clear of its trim handles, so you can read the time while you drag.
- Fixed: the Size and Opacity sliders now always show their value (for example 92 px and 100%) inside the track, so you can read it without dragging. The number bubble that used to appear under the slider while you drag is gone.
- New: while you drag the Size or Opacity slider, a dot appears in the middle of the canvas on a small paper disc. It grows with the brush size and fades with the opacity, in your current color (grey for the eraser).
- Changed: the PreViz project file extension is now .PVF (PreViz File) instead of .previz. Export, Share project, the Export screen, Help and the README use the new name. Older .previz backups still open, because Open reads the file contents, not the extension.
- Changed: no more floating panels. Lasso, Fill, Selection, Shape, Gradient, Guidelines, Perspective, Symmetry, Light table, Filters, Navigator and Reference now open as one docked card in the Brushes sheet style (rounded, big title, round close button). In portrait it sits right above the play row and the tool bar, in landscape it docks on the right beside the rail. It cannot be dragged or resized, and the canvas above it stays usable.
- Changed: Layers, Drawing Settings and Settings (the top bar menu) are docked sheets in the same style. In portrait Layers fills the lower part of the screen so the canvas stays visible, Drawing Settings and Settings fill the height. In landscape they dock on the right and the canvas stays usable.
- Changed: the Brush button now opens the brush sheet right away. It holds Size and Opacity, My brushes, Library, Scan QR code and Import file. The tabbed Brushes panel with Brush, Assets and Import is gone.
- Changed: Assets and Import moved into More, Shapes and more. Import also has Take photo, brush QR scan and brush file import.
- Changed: the toolbar More button opens a sheet with large rows instead of a small drop down. Import from gallery and Take photo left that list because they live in Shapes and more, Import.
- Changed: the Size and Opacity capsule is fixed at the left and no longer moves.
- Changed: one slider look everywhere. The Size and Opacity capsule style (thick rounded track, blue fill, round knob) is now used by every slider: tool panels, Drawing Settings, layer opacity, brush size and opacity, and the vertical Size and Flow sliders in Simple mode. The knob carries an icon for Size and Opacity.
- Fixed: the shot preview showed the dialogue caption twice in Animatic mode (the preview's own caption plus the Studio caption bar). Only the preview caption is shown now, and the Captions switch controls it.
- Fixed: in the portrait Animatic view the canvas was cut at the picture's own edges when you tilted, zoomed or moved it while drawing (a tilted page showed as a triangle). The canvas view now uses all the free space between the top bar and the bottom panel, and the picture stays where it was.
- Fixed: the dashed safe area frame no longer draws over the timeline and the panels below the preview when the canvas is tilted, zoomed or moved.
- Fixed: in the full timeline (Editor page) tapping a panel in the SHOT track did nothing, because its tap area sat at the left edge of the track instead of on the panel. Tapping a panel now selects it, and tapping the selected one opens its menu.
- New: the panel action row (add, duplicate, move, merge, select, times, delete) pops in tile by tile with a small bounce when you tap a panel, and each tile dips when pressed.
- Changed: the timeline options menu (the gear) is a card of icon tiles with a small caption: Snap, Move later, Audio, Beat, Hold, Aspect, Safe areas, Captions and Onion skin. Lit tiles are switched on. Onion skin is new in this menu.
- Changed: in Animatic mode the color picker docks low on the screen, right above the play row like the other docked cards, instead of floating under the top bar where it was far from your thumb and cut off. It is wider and taller, so shades, harmony and swatches need less scrolling, and Pick from canvas is a round button beside the hex field.
- Removed: Reset floating positions from the Settings menu in Animatic mode.

## PreViz Animatic 1.3 (open source merge, parts 1 and 2)

- New: MP4 export. Export, MP4 video renders the animatic as H.264 at 480, 720 or 1080 px wide, with camera moves, dissolves, captions and your audio takes mixed in, and saves it to Movies/PreViz. Share works too. The range chips (All or one scene) apply.
- New: import brushes from files. Brushes, Import, Import brush file now opens .abr, .kpp, .bundle, .gbr, .gih, .brush, .brushset and .wbrush files, plus a plain picture as a tip. A pack adds every brush in it to My brushes.
- New: imported brushes draw with their own tip. The engine stamps the tip along the stroke using the brush's spacing, angle, scatter, size jitter and flow, and it works with pressure, symmetry, opacity and color. Brushes you already had are unchanged.
- Changed: in landscape the Layers button moved from the drawing tools to the right rail, under Dialogue. Portrait keeps it in the Draw panel.
- Changed: Shot, Camera and Dialogue are now one Shot panel with duration, transition, camera move, dialogue, notes and the shot menu in that order. Portrait has three tabs (Timeline, Shot, Draw) and the landscape rail one Shot button.
- Removed: the floating Show timeline button. The timeline switch in the right rail does the same.
- Changed: portrait drawing. Tapping Draw turns the bottom bar into the drawing tools (Brush, Eraser, Lasso, Fill, Color, Layers, More), and the Draw slot becomes Exit, which goes back to the timeline. Play, time, previous, next and loop sit just above that bar. Size and Opacity are vertical sliders on the left edge.
- Changed: in portrait the canvas stays centered between the top bar and the bottom panel in every tab, and it no longer moves when you enter or leave Draw. The bottom panel has one fixed height with play, time and loop inside it.
- Changed: Size and Opacity are now the same single capsule as the Studio editor, with the brush and contrast knobs stacked under a ⋯ grip. Hold the grip and drag to float it anywhere. It sits left of the preview in landscape and at the left of the bottom panel in portrait.
- Changed: the Timeline now opens as the frame strip (thumbnails: tap to pick, hold and drag to reorder, hold still for the shot menu). The Expand chip opens the full timeline with the CAM FX, SHOT and audio tracks, and Collapse closes it again. In portrait the strip, play row and chips sit right above the bottom tabs. In landscape the bottom dock shrinks to fit the strip.
- Changed: portrait drawing again. The big empty panel behind the drawing tools is gone, only the tool bar keeps its background. Play now sits between Previous and Next with the time on the left and Loop on the right, in every portrait view. Size and Opacity is a slimmer, taller capsule floating at the left above the play row.
- Changed: portrait, the dark panel behind the Timeline and Shot views is gone too; only the bottom tab bar keeps a background. The play controls are centered. The frame strip has its toggle button back on the left (onion skin, expand and Select), next to the thumbnails.
- Changed: the ⋮ menu has the same look as the rest of the editor: dark card, small section labels and compact switches. View actions (Flip H, Flip V, Reset, Zen) are one row of tiles, Stabilizer and Drawing Settings are one entry, Onion skin and Global pressure are switches, and Workspace, Toolbar tools, Reset floating positions and Show tour moved into Layout and help. Workspace only lists the Animatic panels.
- Changed: the timeline buttons are icons now: collapse, delete clip, add shot, duplicate shot and options. In portrait they are centered under the play row.
- Changed: in portrait the Layers button moved from the drawing tool bar to the top bar, between Redo and the menu. It lights up while the layers sheet is open.
- Credit: the MP4 encoder, audio mixer and brush file parsers are adapted from an open source project (Apache License 2.0), see NOTICE.

## PreViz Animatic 1.2

- Changed: far fewer things on screen at once. The Draw panel now shows only Brush, Eraser, Lasso, Fill, Color, Layers and a ⋯ button. Filters, shapes, import, perspective grid, transform, selection, move and smudge moved into the ⋯ menu. Size and Opacity only show for the brush, eraser and smudge.
- Changed: portrait. Undo and redo take the mic's place in the top bar while you draw. The preview has one small eye button for Safe areas, Captions and the aspect ratio instead of three overlays.
- Changed: landscape. Drawing tools are a vertical rail on the left of the preview with Size and Opacity as two vertical sliders beside it, so the preview keeps its full height. The timeline folds to its transport row while Draw is on and opens again when you leave it. The top bar only has the mic, undo and redo (while drawing), export and the menu; the Draw, Shot, Camera and Dialogue buttons, the shot list and the timeline switch sit in the right rail.
- Changed: the timeline buttons are + Shot, Duplicate and Options. Snap, Move later shots, beat and hold markers and + Track are inside Options.
- Changed: tapping the brush again still opens Brushes, and Save is no longer in the Draw tools (the menu still has it and the project saves by itself).

## PreViz Animatic 1.1

- Changed: the shot screen is much cleaner. Portrait now keeps the preview and the play controls fixed, and a bottom bar with Timeline, Shot, Camera, Dialogue and Draw opens one tool at a time. Nothing scrolls the preview away anymore.
- Changed: Safe areas, Captions and the aspect ratio moved onto the preview as small overlay buttons and hide while you draw or play.
- Changed: landscape now gives the preview the most room. A slim tool rail on the right opens Shot, Camera and Dialogue as one panel and Draw shows the drawing tools under the preview. The timeline can still be hidden from the top bar.
- Changed: the timeline buttons are in one short row in a more useful order, and Loop sits next to play.

## PreViz Animatic 1.0

- Removed: the Nothing style. Saved choices fall back to Classic.
- Changed: the last leftover colors now follow the blue too (Animation mode pink, the tour tip lightbulb, beat markers and the camera safe-area dashes). Red stays only for warnings, holds and onion skin.
- Changed: one blue accent across the whole app (the Animatic screen is blue instead of amber).
- Changed: easier for beginners. The Home empty state shows three plain steps, the Animatic tour is shorter and numbered in the order you work, and the timeline buttons have clearer names (Move later shots, + Beat marker, + Hold marker).
- New: Help, Basic tips starts with a five step Quick start, and the FAQ explains what a shot is and what each timeline button does.
- Fixed: tapping Draw crashed the app (a scrolling tool pill sat inside the scrolling tool row).


- New app: PreViz Animatic (com.previz.app), a standalone animatic app with the full drawing toolset built into Animatic mode.
- New: the Draw chip opens the full Studio toolset under the preview (see README).
- New: layers drawer, filters, more tools, perspective grid, transform, selection, move, smudge, import and the Brushes panel work in Animatic.
- Changed: tool panels and menus open over the whole screen, so they are not cut off by the small phone preview.
- Changed: new installs start with the Studio panels on (layers, perspective, camera, captions, audio, inspector). Help and the tour describe the merged tools.

## 1.25

- Fixed: playback starts the moment you press play. The pictures of the frames are now kept between plays and made in the background while you work, instead of being rebuilt one by one every time. Saving the current frame as play starts no longer throws away the pictures that were ready, which was what made playback stall for a few seconds.

## 1.24

- New: Scan QR code reads PreViz Animatic brush QR codes with the camera or from a screenshot in the gallery. The brush is added to My brushes with its name and settings.

## 1.23

- Changed: toolbars are smaller on tablets. The whole UI scale tops out at 110% (it used to reach 145%), so the top toolbars, the left slider pill and the floating panels stay at a size close to a phone.
- Changed: in Animation mode the Duplicate button in the top bar is now Layers. It shows or hides the Layers panel (on screens too small for the panel it opens the layer editor in the dock). Duplicate frame is still in the dock.
- New: Animatic mode can hide its left and right panels. The shot list and the shot inspector each have a button in the top bar (landscape) or the Inspector chip (portrait), and a switch under the menu, Workspace. The preview grows into the space.
- New: both Animation and Animatic mode have a timeline toggle: the Timeline button in the top bar, Hide timeline in the dock chips and a Show timeline button when it is hidden. It is the same switch as Workspace, Panel strip.
- Changed: the Home screen's four camera blueprints are now the four modes (Simple, Studio, Animatic, Animation). Tap one to switch the whole app to it. The mode in use is outlined in its own color.
- Changed: the old color wheel is gone. The new color picker has a saturation and brightness square with a hue ribbon, a shade ladder, harmony colors (opposite, near, triad), your swatches, recent colors and a hex field.
- New: Pick from canvas in the color picker is an eyedropper. Touch and drag over the picture to see the color in a ring, lift to take it.

## 1.22

- New: every accent color in the app now follows the mode. Simple is mint, Animatic amber, Animation pink and Studio keeps its blue. Buttons, switches, outlines, highlights, the tour and the settings all change with the mode. The Nothing style keeps its red.
- Back: the dock of Animation and Animatic mode can be dragged taller or shorter by its grip. Tapping the grip folds the dock down to its transport and back. Switching the timeline off in Workspace hides the dock completely, as before. The height and the fold are kept while you work.
- Changed: the settings are smaller. The menu behind the three dots is a compact card on tablets (it used to grow up to 45% with the screen), with tighter rows. The Home settings, theme and help sheets are narrower with smaller rows and tiles.
- Cleaned up: removed 35 unused imports across 14 files and unused code left from the old layer drawer in Animation mode.

## 1.21

- Fixed: Animatic mode has Delete clip again (it shows when an audio clip is picked on the timeline), + Track, and the Hold marker on wide screens. The chips scroll sideways when they do not all fit. The duration buttons in the inspector follow the Ripple setting again.
- New: Animation mode has a Thumbnails chip (landscape: under the dopesheet, portrait: in the chip row). It swaps the dopesheet for the frame pictures: tap to pick, hold and drag to reorder, hold without moving for the frame menu, plus a tile to add a frame.
- Not included: the audio tracks in Animation mode. Switch to Animatic or Studio to edit audio.

## 1.20

- Redesigned: Animatic mode now follows the new Animatic board. Phone portrait: back, "Shot 02 of 5", a red mic button for voice over, the amber mode button and the menu; the preview with a dashed safe area frame and the caption; a play button with the timecode and previous and next shot; a card with duration, camera move and cut; and a dock with the timeline and the shot chips (+ Shot, Duplicate, Beat, Hold, Ripple, Snap, Loop). The page scrolls on short screens. Wide screens and landscape: back, title and an Animatic tag, Record VO, export, mode and menu along the top; the shot list on the left, the preview with Safe areas, Captions, the aspect ratio and Draw chips in the middle, and the shot inspector on the right (duration, camera move, transition, dialogue, notes); and the transport and timeline in the dock.
- New: the preview does not draw unless the Draw chip is on, so a stray touch cannot mark the picture while you work on timing. Draw brings up a small pill with brush, eraser, lasso, fill, undo, redo and the color.
- New: Edit camera in the inspector opens camera editing on the preview, with Start, End and Perform (record a move live). Static, Pan, Zoom and Tilt set the move as before.
- Changed: the floating "Shot and camera" card, the mic button and the old toolbar are gone in Animatic mode. Record VO opens the audio pad. The timeline body (shots, camera strip, dialogue and audio tracks, trimming and audio dragging) is the same one as before, now without its own header. Animatic mode has its own seven step tour.
- Not included: the Fade transition and Split shot from the design (the app has neither), and the Outfit typeface. The duration stepper moves in quarter seconds, with 1 frame buttons for fine changes.

## 1.19

- Redesigned: Animation mode now follows the new Animation board. Portrait: back, "Frame 12 / 48", undo and redo, the pink mode button and the menu along the top; the canvas with an Onion tag; one tool pill (brush, eraser, lasso, fill, select, move) with the color dot; and a dock with previous, play, next, loop, fps and Onion, the dopesheet and a row of frame chips (+ Frame, Duplicate, Hold +1, Delete, Layers, Frame menu). Wide screens and landscape: back, title and an Animation tag at the top left, a tool pill in the middle, save, export, duplicate, mode and menu at the top right; the tools in a column on the left with the color dot and four swatches; a Layers and Onion skin panel on the right; and a bigger dock along the bottom.
- New: the dopesheet. One column per frame (panel), one row per layer. A pink dot is a layer with a drawing on that frame, a bar is an empty layer, the pink outlined column is the playhead and follows playback. Tap a cell to jump to that frame and pick that layer. In Select several mode a tap picks frames.
- New: onion skin shows up to two frames each side, past in red and future in green (Animation mode only). On wide screens Before and After in the right panel cycle 0, 1 and 2.
- New: tapping the brush while it is selected opens a small Size and Opacity card (All brushes opens the Brushes panel).
- Changed: Animation mode no longer shows the top toolbar, the Size and Opacity sliders or the panel strip. The old layer drawer is still there under Layers or Layer options, and the Frame menu holds move, merge and adjust all. Animation mode has its own seven step tour.
- Changed: layers are no longer a floating drawer in Animation mode. The right panel (wide screens) or the Layers chip in the dock (portrait) holds the layer list with opacity, blend, blue pencil, alpha lock, + Layer and Delete layer.
- Changed: in Animation mode every frame shares the same layers. Adding, deleting, hiding, locking or changing a layer applies to all frames, new frames start with empty copies of them, and frames that were missing a layer get one automatically.
- Not included: ease curves, playback speed, loop range and reverse from the design (the app has none), and the Outfit typeface. The fps chip only shows the project fps. The hand button fits the canvas to the screen.

## 1.18

- Redesigned: Simple mode now follows the new Simple board. The canvas is full screen with nothing but floating controls over it. Portrait: back, a "Simple" tag, undo and redo, the mint mode button and the menu along the top; a Size slider on the left edge and a Flow slider on the right edge; one pill at the bottom with brush, eraser, lasso, fill and the current color. Wide screens and landscape: back at the top left, the tag with the sketch name in the middle, one pill at the top right (undo, redo, save, mode, menu), the tools in a column on the left (plus Text), Size and Flow side by side on the right, and a row of six color swatches and + at the bottom.
- Changed: Simple mode no longer shows the top toolbar or the panel strip. If a storyboard has more than one panel, a small previous / next pill appears under the top row. Switch to Studio for layers, filters, camera and the timeline.
- Changed: Simple mode has its own six step first-time tour. Tool panels (lasso, fill, brushes) open below the top row.
- Not included: the Outfit typeface from the design (the app keeps the system font).

## 1.17

- New: floating bars and cards scale with the device. The toolbar pills, tool panels, layer drawer, Drawing Settings, settings menu, tour card and mic button follow the screen's smallest side: slightly smaller on small phones, up to 45% larger on tablets. Panels never grow wider than the screen.
- New: Drawing Settings has a ? button that explains every section (Stylus, Curve Tool, Gesture, View). The Create layout form explains aspect ratio and frame rate.
- New: the first-time canvas tour is now 13 steps (welcome, brush, eraser, size and opacity, layers, color, toolbar, panel strip, gestures, modes, menu, floating bars, finish) and appears as soon as the canvas opens. It plays once more after this update, and Show tour in the menu replays it.
- New: Basic tips grew from 4 to 14 cards.

## 1.16

- Changed: the three layers look-alikes now have their own icons. Layers (layer drawer) keeps the stacked-layers icon, Animation mode uses the Animation icon, onion skin on the panel strip uses overlapping frames, and Light table in the + menu uses a lightbulb.
- Faster: stroke and selection work no longer builds a new Paint on every use, the eraser reuses one Canvas for the whole stroke, the canvas reuses its layer image wrappers instead of allocating them every frame, and the dashed selection outline is built once.
- Faster: toolbar button fills animate in the draw phase, so pressing and selecting tools no longer recomposes the toolbar on every animation frame.

## 1.15

- Editor modes: a new mode button beside the menu switches between Simple (short toolbar, just drawing), Studio (every tool and panel), Animatic (timing, camera, captions, audio, big timeline) and Animation (onion skin, looping, layer drawer, new panels are short two-frame holds). Each mode is a ready-made workspace; you can still tweak it in Workspace and Toolbar tools. The choice is remembered.
- Release builds now use R8 shrinking (smaller, faster app).

## 1.14

- New: the colour picker follows the radial look: a big sunburst over the canvas instead of a full screen sheet. It bursts out of the colour dot in the toolbar, row by row, and folds back into it when closed. Tap the centre dot or anywhere outside the wheel to close. The color, HSL and RGB are switched with the labels in the middle of the wheel.
- Changed: Blank canvas on the Create storyboard sheet now asks for the layout (name, aspect ratio, frame rate) before you enter the canvas. The separate "Presets and aspect ratios" row is gone.

## 1.13

- Changed: the Play button on the timeline and on the panel strip now plays the whole timeline right in the editor, over the canvas. It starts from the first frame and the playhead follows along. The button turns into Pause while it plays, and tapping the picture stops it. Loop repeats it.
- Changed: Artwork Playback (settings menu, or the round play button when the strip is hidden) is the full screen player for the whole timeline.
- New: Select button on the timeline header and the panel strip. Tap several panels, then change them at once: Length, Duplicate or Delete. Panel menu has "Select several panels" too.

## 1.12

- Fixed: build error "Platform declaration clash" on setRot (the function is now applyRot).
- Changed: Toolbar tools is now a page of the settings menu, styled like Workspace, instead of a floating dialog.
- New: the Brushes panel has three tabs: Brush (My brushes and Library), Assets (13 stickman silhouette poses in your ink colour, plus pictures you imported) and Import (import from gallery, scan a brush QR code, import a brush file).
- Changed: the Perspective grid button on the top toolbar opens the grid panel directly.
- Fixed: the three-finger double tap for Zen mode is more forgiving (looser timing, small finger jitter no longer cancels it). The hint at the bottom can also be tapped to leave Zen mode.
- New: Navigator in the + menu opens a floating overview of the whole drawing. Tap or drag in it to move the canvas, with Fit, minus and plus.

## 1.15

- Changed: the settings menu (three dots) follows your reference order and look: a navy to maroon glass tint, then Workspace, Panel, Customize toolbar, flips, Reset view, Zen mode, Artwork Playback, Animation Assist, Stabilizer, Global pressure (switch), Drawing Settings, Reset floating positions, Project structure, Export, Save and Back to home.
- Changed: with the Top toolbar off, the brush size and opacity sliders, panel strip toggle, undo and redo stay on the canvas (they float over it and take no space); only the top strip is removed.
- Fixed: the Audio scratchpad now fits phone landscape (width follows the screen, content scrolls).
- Changed: the portrait Layout inspector toggle reads "Close inspector" with an X.

## 1.10

- New: the settings menu (three dots) is a clean icon list: Workspace and Panel open as sub pages, then Horizontal and Vertical Flip, Reset view, Zen mode, Animation Assist (onion skin), Artwork Playback, Drawing Settings, Stabilizer, Customize toolbar, Reset floating positions, Project structure, Export, Save and Back to home.
- New: Drawing Settings floating panel with Stylus (Pen Mode, finger touch function, stylus pressure), Curve Tool (hold still to snap a stroke to a line or ellipse, pause time, tolerance, shape recognition), Gesture (two and three finger tap function, rotation auto-snap) and View (stabilizer, onion skin, overlay opacity). The View tab in the layer drawer moved here.
- New: audio clips can be trimmed from either edge (select a clip first) and dragged to another audio track. Playback honours the trim.
- New: the layer drawer, tool panels, Drawing Settings and the Brushes panel can be resized (corner grip, or the left edge for Brushes). Hide is now an X button.
- Changed: panel strip toggle, undo and redo moved out of the slider capsule to sit on top of the timeline.
- Changed: switching the Top toolbar off now removes the whole top strip so the canvas uses the full screen. A small menu button stays in the top right corner.
- Fixed: the Brushes panel was cut off in phone landscape. It is now drawn inside the editor, not in a separate dialog window.

## 1.9

- Fixed: a transform or a zoomed canvas no longer draws over the top toolbar, the canvas area is now clipped.
- Fixed: the Layers, Grid and View panel is now a floating card you can drag by its grip, so it no longer squeezes the canvas or sits over the brush and eraser bar. It opens at the top left beside the toolbar, and Reset floating positions puts it back.
- Fixed: the workspace menu (the three dots) is now a scrollable floating card capped to the screen height, so Project structure and Export are never cut off.
- New: floating indicator. Movable bars show a small grip that lights up, lift slightly while held, and a "Floating" label appears at the top while anything is being moved.
- New: canvas tilt chip. A two finger twist now snaps level within 3 degrees, and a chip appears while the canvas is tilted so you can tap to level it.
- New: two looks, Liquid glass and Nothing, next to Classic. Pick one under Settings, Theme. Both follow dark and light.
- New: animations. Top bar slides in, tool buttons pop when selected, back and menu buttons press and the menu icon turns, workspace menu items rise in one by one, tour card eases between steps with progress dots, style cards spring.

## 1.8

- Tool panels: the drag handle now sits inside the card instead of floating above it, and cards ease in when they open.
- Lasso: the lasso button opens its own panel with Fill and Erase modes and an opacity / strength slider. Lasso erase rubs out everything inside the loop on the active layer and respects a selection. The loop shows red in erase mode.
- Share menu: "Share PSD (layers)" is replaced by "Share PDF", a flattened single-page PDF of the panel.
- Brush size and opacity sliders show a number bubble while you drag (size in px, opacity in %), and it lingers briefly after you let go.
- Colour picker: new full-screen picker with a rotating sunburst (drag to spin with momentum, pinch to zoom, two fingers to move, tap the readout to reset), plus HSL and RGB tabs. Swatch codes and colours are generated by the app.
- Small animations: tool buttons dip when pressed and fade between selected states, picker opens with a spin, home cards rise in one after another and dip when pressed.
- Home screen: header shows the storyboard count, Open file and From audio quick actions, section headers with counts and a grouped grid/list switch, blueprint cards show shot counts, wider storyboard cards, a larger left column in landscape, and an extended "New storyboard" button at the bottom right.

## 1.6

- Filters: Gaussian blur, motion blur, sharpen, noise, black and white, sepia, cool/warm, edge outline, bloom, invert. They apply to the active layer, or only to the selection.
- Selection tool: magic wand, lasso, polygon, rectangle, ellipse and layer content, with Add, Subtract, Invert, Select all and Clear. Brush, eraser, fill, lasso fill, shapes, gradients and filters all stay inside the selection.
- Fill settings: tolerance, extend edges, fill opacity and an "active layer only" option.
- New "+" menu: magic paint bucket, import picture, reference picture, navigator, shape tool, symmetry, guidelines (grid, thirds, centre), text tool, gradient tool, light table.
- Share menu: export JPEG or PNG to Pictures/PreViz Animatic, share JPEG, PNG, layered PSD or the whole project (.PVF).
- The old rectangle "Select" button is now called "Move area".

## 1.5

- Timeline: tracks scroll up and down with the labels staying in sync, rows are taller, and the timeline can be resized by dragging the handle at its top.
- Camera: fixed the crash when taking a photo (the camera permission was never requested at runtime).
- Camera and microphone now show an "Allow access?" explanation before the system prompt, plus an "Open settings" shortcut if refused.
- 4 new built-in brushes and 16 new library brushes.

PreViz Animatic 1.4 (on-device build)

Added: Layer blend modes (15 modes) from the chip on each layer row or the Blend row under opacity.
Added: Stabilizer slider in the View tab. It smooths brush, eraser and smudge strokes and is remembered between sessions.
Added: Colour wheel picker with a brightness slider, hex readout and quick swatches.
Changed: Home, Help, Settings and About sheets are floating cards.
Changed: In landscape the strip, undo and redo pill is a vertical capsule under the sliders.
Fixed: Two-finger undo no longer rolls the whole project back (screen blink).
New logo.

PreViz Animatic 1.3 - Timeline control, reorder and brush QR

Changed: The ring beside undo and redo is now a timeline show/hide toggle, updated on all four existing canvas boards. The ring was only a brush-size preview with no function, and it is now gone.
Added: Timeline hidden board, with a larger canvas, a < 1 / 5 > panel switcher, and play and mic kept.
Added: Reorder panels board, with a lifted panel, a dashed drop slot and a "Drag to reorder panels" hint.
Added: Brush panel with a "Scan QR code" button, "Import file", My brushes and Library tabs, and a share-as-QR button on each brush.
Added: Scan brush QR board, with a camera viewfinder, Gallery and Flash buttons and a "Soft Ink" brush found card with "Add to my brushes".
Kept: The expand button in the strip, for the multi-track view.
