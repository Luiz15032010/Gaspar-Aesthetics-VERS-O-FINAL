#!/usr/bin/env sh
set -eu
GRADLE_VERSION="8.13"
GRADLE_SHA256="20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78"
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
BOOTSTRAP_DIR="$GRADLE_USER_HOME/gaspar-bootstrap"
GRADLE_HOME="$BOOTSTRAP_DIR/gradle-$GRADLE_VERSION"

if [ ! -x "$GRADLE_HOME/bin/gradle" ]; then
    echo "Preparando Gradle $GRADLE_VERSION na primeira execucao..."
    mkdir -p "$BOOTSTRAP_DIR"
    ZIP_FILE="$BOOTSTRAP_DIR/gradle-$GRADLE_VERSION-bin.zip"
    if command -v curl >/dev/null 2>&1; then
        curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$ZIP_FILE"
    elif command -v wget >/dev/null 2>&1; then
        wget -O "$ZIP_FILE" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    else
        echo "Instale curl ou wget para baixar o Gradle." >&2
        exit 1
    fi

    if command -v sha256sum >/dev/null 2>&1; then
        ACTUAL_SHA256="$(sha256sum "$ZIP_FILE" | awk '{print $1}')"
    elif command -v shasum >/dev/null 2>&1; then
        ACTUAL_SHA256="$(shasum -a 256 "$ZIP_FILE" | awk '{print $1}')"
    else
        echo "Nao foi encontrado utilitario para verificar SHA-256." >&2
        rm -f "$ZIP_FILE"
        exit 1
    fi

    if [ "$ACTUAL_SHA256" != "$GRADLE_SHA256" ]; then
        echo "Falha na verificacao SHA-256 da distribuicao Gradle." >&2
        rm -f "$ZIP_FILE"
        exit 1
    fi

    if command -v unzip >/dev/null 2>&1; then
        unzip -q "$ZIP_FILE" -d "$BOOTSTRAP_DIR"
    else
        echo "Instale unzip para extrair a distribuicao Gradle." >&2
        rm -f "$ZIP_FILE"
        exit 1
    fi
    rm -f "$ZIP_FILE"
fi

exec "$GRADLE_HOME/bin/gradle" "$@"
