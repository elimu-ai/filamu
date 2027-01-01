# Filamu 🎬

Android app for watching videos.

<img width="241" alt="Screenshot 2025-07-09 at 21 24 03" src="https://github.com/user-attachments/assets/7ee9a934-fa1f-4814-a0ac-d12b06bb49c0" />
<img width="240" alt="Screenshot 2025-07-09 at 21 23 57" src="https://github.com/user-attachments/assets/27b126a1-9189-429c-a563-ccd8d377f52c" />


Literacy skills:
* [`LETTER_IDENTIFICATION`](https://github.com/elimu-ai/wiki/blob/main/literacy-skills/LETTER_IDENTIFICATION.md)
* [`FAMILIAR_WORD_READING`](https://github.com/elimu-ai/wiki/blob/main/literacy-skills/FAMILIAR_WORD_READING.md)

## Development

### Open a Skill Category 🎯

Other apps can open the video list filtered by a skill, by adding one of these string extras to the launch
Intent. The value is the name of a `LiteracySkill` or `NumeracySkill`.

* `ai.elimu.extra.LITERACY_SKILL`
* `ai.elimu.extra.NUMERACY_SKILL`

Use `FLAG_ACTIVITY_CLEAR_TASK`, so that the extra is also received if the app is already running.

```
adb shell am start --activity-clear-task -n ai.elimu.filamu.debug/ai.elimu.filamu.MainActivity \
    --es ai.elimu.extra.LITERACY_SKILL LETTER_IDENTIFICATION
```

### Content Provider Utils 🛠️

If you want to make changes to the elimu.ai Content Provider's utility library, see testing instructions at https://github.com/elimu-ai/content-provider/blob/main/README.md#utils-snapshot

### Release 📦

To perform a release, follow these steps:

1. Merge your PR into the `main` branch
1. Wait for the ["Gradle Release"](https://github.com/elimu-ai/filamu/actions/workflows/gradle-release.yml) workflow to complete
1. Ensure that the new release version appears at https://github.com/elimu-ai/filamu/releases

---

<p align="center">
  <img src="https://github.com/elimu-ai/webapp/blob/main/src/main/webapp/static/img/logo-text-256x78.png" />
</p>
<p align="center">
  elimu.ai - Free open-source learning software for out-of-school children 🚀✨
</p>
<p align="center">
  <a href="https://elimu.ai">Website 🌐</a>
  &nbsp;•&nbsp;
  <a href="https://github.com/elimu-ai/wiki#readme">Wiki 📃</a>
  &nbsp;•&nbsp;
  <a href="https://github.com/orgs/elimu-ai/projects?query=is%3Aopen">Projects 👩🏽‍💻</a>
  &nbsp;•&nbsp;
  <a href="https://github.com/elimu-ai/wiki/milestones">Milestones 🎯</a>
  &nbsp;•&nbsp;
  <a href="https://github.com/elimu-ai/wiki#open-source-community">Community 👋🏽</a>
  &nbsp;•&nbsp;
  <a href="https://www.drips.network/app/drip-lists/41305178594442616889778610143373288091511468151140966646158126636698">Support 💜</a>
</p>
