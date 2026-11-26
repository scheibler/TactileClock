# Change log



## v2.6.3: Released at 2026-11-26

- Enable R8 code and resource shrinking: APK size reduced from 6.3 MB to 1.2 MB
- Update Android Gradle plugin to 9.5.3, Gradle to 9.9.2 and dependencies
- Larger horizontal screen margin and consistent spacing between elements
- Dialog content aligned with the dialog title
- Info screen: source code link replaced by a button, app name shown as heading, missing space after "Version:" added
- Tab bar: indicator in heading color, tab names without all caps and in larger text, tabs fill the whole width
- Headings: uniform style with more space above, no trailing colons
- Headings are announced as headings by screen readers on Android 8 and older too
- Touch targets of at least 48dp for switches, radio buttons and sliders
- Clock tab: vibration switch renamed to "Enable vibration"
- Settings: test panel at the bottom no longer covers the last settings
- Fix typo in German info screen
- Fix crash of the Tasker action and the launcher shortcut when the power button shortcut and the watch are off
- Landscape: content and menu no longer covered by the camera cutout or the navigation bar



## v2.6.2: Released at 2026-06-23

- Rebuild .apk because reproducible build failed for version 2.6.1 on f-droid



## v2.6.1: Released at 2026-06-21

- Add support for Android 17 (SDK 37)



## v2.6.0: Released at 2026-01-18

- Add Tasker integration
- Add Ukrainian translation



## v2.5.1: Released at 2025-12-29

- Add stop-clock action to the service notification
- Add audio ducking during Greenwich time signal playback
- Update tutorial text



## v2.5.0: Released at 2025-12-16

- Duration of short and long vibrations configurable in settings
- Add test of time vibration to tutorial and settings
- When the screen is turned off and on, either a warning vibration or the current time can be vibrated
- Greenwich Time Signal plays at the top of every hour
- Leading zeros in hour and minute field omitted (#3)
- Revise tutorial text and fix some bugs in the help dialog
- Add Spanish translation
- Update screenshots and app store descriptions
- Add a GitHub funding file



## v2.4.0: Released at 2025-07-09

- More space between the top edge of the screen and the first main menu item "settings" (#2)
- Support for Android 16 (SDK 36)



## v2.3.0: Released at 2024-05-11

- Added shortcut to vibrate the current time
- Increased vibration intensity for Android versions >= 8
- Fixed drifting alarms
- Updated to ViewPager2 and other small ui fixes



## v2.2.0: Released at 2024-03-25

- Support for Android 14 (SDK 34)



## v2.1.0: Released at 2020-06-06

- Added announcement vibration for watch
- Removed auto-disable watch feature
- Support for Android api 29 (Q)
- Migration to AndroidX
- Code cleanup and bug fixes



## v2.0.1: Released at 2018-01-12

- Additional space character in application title



## v2.0.0: Released at 2018-01-08

- Converted into Gradle project
- Supports API 27 (Android 8.1)
- Layout changes:
    - Tab "start" was renamed to "shortcut"
    - New Tab "watch" for continuous vibration of the current time
    - Tabs "settings" and "info" moved into the "more options" menu in the upper right corner of the screen
- Low-priority status notification
- Option to select the power button shortcut click interval
- Fixed several small bugs



## v1.1.0: Released at 2016-10-03

- New options:
    - Time component order: choose between hours,minutes and minutes,hours
    - Warn vibration, if display was turned off,on instead of on,off
- Time interval changes (upper boundary pushed from 1000 to 1500 ms)



## v1.0.2: Released at 2016-08-07

- Added switch to enable and disable the service
- Material design
- New project website at the info tab



## v1.0.1: Released at 2016-05-06

- added tabs
- improved application description



## v1.0.0: Released at 2016-05-03

- initial release.

