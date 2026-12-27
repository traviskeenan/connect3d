#!/usr/bin/env bash
# Packages the game, with its own Java, for the system this runs on.
# Usage: packaging/package.sh 1.0.0
# The result is written to target/package/.
set -euo pipefail
cd "$(dirname "$0")/.."

version=${1:?Usage: packaging/package.sh <version>}
if [[ ! $version =~ ^[1-9][0-9]*\.[0-9]+\.[0-9]+$ ]]; then
	echo "The version must look like 1.0.0 and not start with 0, which macOS doesn't accept" >&2
	exit 1
fi

options=()
case "$(uname -s)-$(uname -m)" in
	Linux-x86_64)
		natives=natives-linux
		angle=linux/x86_64
		icon=connect3d.png
		;;
	Darwin-arm64)
		natives=natives-macos-arm64
		angle=osx/arm64
		icon=connect3d.icns
		# macOS only allows windows to be opened from the main thread
		options+=(--java-options -XstartOnFirstThread --mac-package-identifier com.keenanfamily.connect3d)
		;;
	MINGW*-x86_64 | MSYS*-x86_64)
		natives=natives-windows
		angle=windows/x86_64
		icon=connect3d.ico
		;;
	*)
		echo "Packaging isn't set up for $(uname -s) on $(uname -m)" >&2
		exit 1
		;;
esac

out=target/package
input=$out/input
rm -rf "$out"
mkdir -p "$input"

./mvnw --batch-mode --no-transfer-progress package dependency:copy-dependencies \
	-DincludeScope=runtime -DoutputDirectory="$PWD/$input"
cp target/connect3d-*.jar "$input/connect3d.jar"
cp -R packaging/licenses "$input/licenses"

# The engine brings native libraries for every system; keep only this one's
for jar in "$input"/*-natives-{linux,macos,windows}*.jar; do
	[[ $jar == *-$natives.jar ]] || rm "$jar"
done
angle_jar=$(echo "$input"/angle-natives-*.jar)
unpacked=$out/angle
mkdir -p "$unpacked/$(dirname "native/angle/$angle")"
(cd "$unpacked" && jar --extract --file "../../../$angle_jar" "native/angle/$angle")
[[ -n $(ls "$unpacked/native/angle/$angle") ]]
rm "$angle_jar"
jar --create --file "$angle_jar" -C "$unpacked" native
rm -r "$unpacked"

jpackage --type app-image --name Connect3D --app-version "$version" \
	--input "$input" --main-jar connect3d.jar --main-class com.keenanfamily.connect3d.Application \
	--java-options --enable-native-access=ALL-UNNAMED ${options[@]+"${options[@]}"} \
	--icon "packaging/icons/$icon" --dest "$out"
rm -r "$input"

case $natives in
	natives-linux)
		tar -czf "$out/Connect3D-$version-linux.tar.gz" -C "$out" Connect3D
		;;
	natives-macos-arm64)
		codesign --verify --deep --strict "$out/Connect3D.app"
		# Unlike zip, ditto keeps everything macOS needs, such as symbolic links
		ditto -c -k --keepParent "$out/Connect3D.app" "$out/Connect3D-$version-mac-apple-silicon.zip"
		;;
	natives-windows)
		jar --create --no-manifest --file "$out/Connect3D-$version-windows.zip" -C "$out" Connect3D
		;;
esac
ls -l "$out"
