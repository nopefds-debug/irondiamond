name: build
on: [push, workflow_dispatch]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 21
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: 9.2.1
      - name: Build
        run: |
          f=$(find . -name fabric.mod.json | head -1)
          if [ -z "$f" ]; then echo "The src folder was not uploaded"; exit 1; fi
          d=${f%/src/main/resources/fabric.mod.json}
          [ -f "$d/build.gradle" ] || cp build.gradle settings.gradle gradle.properties "$d/"
          cd "$d"
          gradle build
      - uses: actions/upload-artifact@v4
        with:
          name: irondiamond
          path: '**/build/libs/*.jar'
          if-no-files-found: error
