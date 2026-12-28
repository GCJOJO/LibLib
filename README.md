# LibLib

A library mod for Minecraft 1.21.1 (Fabric and NeoForge).

## Features
- GUI elements and animated rich text (BBCode)
- Tweens and easings
- Camera control, camera shake and screen fades
- Per-player saved data

## Requirements
- [Architectury API](https://modrinth.com/mod/architectury-api)
- [Fabric API](https://modrinth.com/mod/fabric-api) (Fabric only)

## For developers
```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    // LibLib-common, LibLib-fabric or LibLib-neoforge
    modImplementation "com.github.GCJOJO.LibLib:LibLib-common:0.2.12-mc1.21.1"
}
```
Learn more at our [wiki](https://gcjojo.github.io/LibDocs/LibLib).

## License
Copyright (C) 2026 [GCJOJO](https://github.com/GCJOJO)

Licensed under [LGPL-3.0-only](LICENSE.txt). Third-party licenses are listed in [THIRD_PARTY_LICENSES.txt](THIRD_PARTY_LICENSES.txt).

If you use LibLib in your project, a credit with a link to this page is appreciated!