#!/usr/bin/env python3
"""Prepare a local CraftBukkit artifact from a Paper/Folia bootstrap jar.

Paperclip extracts the patched server jar and its bundled libraries. Maven is
given a generated POM for the server jar so NMS modules can compile against the
exact Minecraft version used by the target Folia build.
"""

from __future__ import annotations

import subprocess
import sys
import zipfile
from pathlib import Path
from xml.sax.saxutils import escape


def main() -> int:
    if len(sys.argv) != 5:
        print(
            "usage: prepare_folia_server.py <bootstrap.jar> <extract-dir> <pom.xml> <version>",
            file=sys.stderr,
        )
        return 2

    bootstrap = Path(sys.argv[1]).resolve()
    extract_dir = Path(sys.argv[2]).resolve()
    pom_path = Path(sys.argv[3]).resolve()
    minecraft_version = sys.argv[4]
    extract_dir.mkdir(parents=True, exist_ok=True)
    pom_path.parent.mkdir(parents=True, exist_ok=True)

    subprocess.run(
        [
            "java",
            "-Dpaperclip.patchonly=true",
            f"-DbundlerRepoDir={extract_dir}",
            "-jar",
            str(bootstrap),
        ],
        cwd=extract_dir,
        check=True,
    )

    server_jar = None
    for candidate in (extract_dir / "versions").rglob("*.jar"):
        try:
            with zipfile.ZipFile(candidate) as archive:
                names = set(archive.namelist())
        except zipfile.BadZipFile:
            continue
        if (
            "org/bukkit/craftbukkit/CraftServer.class" in names
            and "net/minecraft/server/MinecraftServer.class" in names
        ):
            server_jar = candidate
            break

    if server_jar is None:
        raise SystemExit("Could not find the patched Folia server jar in versions/")

    print(f"Selected server jar: {server_jar}")

    libraries_dir = extract_dir / "libraries"
    dependencies = set()
    for library_jar in libraries_dir.rglob("*.jar"):
        parts = library_jar.relative_to(libraries_dir).parts
        if len(parts) < 4:
            continue
        filename, version, artifact = parts[-1], parts[-2], parts[-3]
        group = ".".join(parts[:-3])
        # Main jars are sufficient for compilation; skip platform-specific
        # classifiers such as linux-x86_64 and osx-aarch_64.
        if filename != f"{artifact}-{version}.jar":
            continue
        dependencies.add((group, artifact, version))

    if not dependencies:
        raise SystemExit("No libraries were extracted by Paperclip")

    lines = [
        '<?xml version="1.0" encoding="UTF-8"?>',
        '<project xmlns="http://maven.apache.org/POM/4.0.0">',
        "  <modelVersion>4.0.0</modelVersion>",
        "  <groupId>org.bukkit</groupId>",
        "  <artifactId>craftbukkit</artifactId>",
        f"  <version>{escape(minecraft_version)}-R0.1-SNAPSHOT</version>",
        "  <packaging>jar</packaging>",
        "  <repositories>",
        "    <repository><id>papermc</id><url>https://repo.papermc.io/repository/maven-public/</url></repository>",
        "    <repository><id>minecraft-libraries</id><url>https://libraries.minecraft.net/</url></repository>",
        "    <repository><id>central</id><url>https://repo.maven.apache.org/maven2/</url></repository>",
        "  </repositories>",
        "  <dependencies>",
    ]
    for group, artifact, version in sorted(dependencies):
        lines += [
            "    <dependency>",
            f"      <groupId>{escape(group)}</groupId>",
            f"      <artifactId>{escape(artifact)}</artifactId>",
            f"      <version>{escape(version)}</version>",
            "      <scope>compile</scope>",
            "    </dependency>",
        ]
    lines += ["  </dependencies>", "</project>", ""]
    pom_path.write_text("\n".join(lines), encoding="utf-8")
    print(f"Wrote {pom_path} with {len(dependencies)} dependencies")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
