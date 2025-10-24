#!/usr/bin/env python3

import argparse
import json
import os
import sys
import xml.etree.ElementTree as ET
import urllib.request
import urllib.parse

class DependencyGraph:
    def __init__(self):
        self.installed_packages = {}
        self.load_lockfile()

    def add_package(self, name, version, group_id="com.example"):
        existing = self.installed_packages.get(name)
        if existing:
            existing_version = existing.get('version', existing) if isinstance(existing, dict) else existing
            if existing_version != version:
                raise ValueError(f"Version conflict for package: {name}. Existing: {existing_version}, New: {version}")
        self.installed_packages[name] = {"version": version, "group_id": group_id}

    def remove_package(self, name):
        if name in self.installed_packages:
            del self.installed_packages[name]

    def save_lockfile(self):
        with open("lockfile.json", "w") as f:
            json.dump({"dependencies": self.installed_packages}, f, indent=4)

    def load_lockfile(self):
        if os.path.exists("lockfile.json"):
            with open("lockfile.json", "r") as f:
                data = json.load(f)
                deps = data.get("dependencies", {})
                for name, value in deps.items():
                    if isinstance(value, str):
                        self.installed_packages[name] = {"version": value, "group_id": "com.example"}
                    elif isinstance(value, dict):
                        self.installed_packages[name] = value

graph = DependencyGraph()

def init_command():
    os.makedirs("local-repo", exist_ok=True)
    os.makedirs("packages", exist_ok=True)

    meta = {
        "name": "my-project",
        "version": "1.0.0",
        "author": "Your Name",
        "license": "MIT",
        "description": "A sample Java project",
        "dependencies": {},
        "scripts": {}
    }
    with open("pkg-meta.json", "w") as f:
        json.dump(meta, f, indent=4)

    pom_content = """<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>my-project</artifactId>
    <version>1.0.0</version>
    <properties>
        <maven.compiler.source>11</maven.compiler.source>
        <maven.compiler.target>11</maven.compiler.target>
    </properties>
    <dependencies>
    </dependencies>
</project>"""
    with open("pom.xml", "w") as f:
        f.write(pom_content)

    lockfile = {"dependencies": {}}
    with open("lockfile.json", "w") as f:
        json.dump(lockfile, f, indent=4)

    gitignore = "target/\n*.class\nlockfile.json\nlocal-repo/"
    with open(".gitignore", "w") as f:
        f.write(gitignore)

    print("Project initialized successfully.")

def update_pom():
    if not os.path.exists("pom.xml"):
        return

    tree = ET.parse("pom.xml")
    root = tree.getroot()

    # Find or create dependencies
    dependencies = None
    for child in root:
        if child.tag == "dependencies":
            dependencies = child
            break
    if dependencies is None:
        dependencies = ET.SubElement(root, "dependencies")

    # Clear existing dependencies
    dependencies.clear()

    # Add dependencies from graph
    for name, data in graph.installed_packages.items():
        dependency = ET.SubElement(dependencies, "dependency")
        ET.SubElement(dependency, "groupId").text = data['group_id']
        ET.SubElement(dependency, "artifactId").text = name
        ET.SubElement(dependency, "version").text = data['version']

    # Write back
    tree.write("pom.xml", encoding="utf-8", xml_declaration=True)

def install_command(package_name):
    try:
        meta = None
        group_id = "com.example"
        artifact_id = package_name
        version = None

        # Check if it's a Maven coordinate (groupId:artifactId:version)
        if package_name.count(":") == 2:
            parts = package_name.split(":")
            group_id = parts[0]
            artifact_id = parts[1]
            version = parts[2]
        else:
            # Try local first
            meta_file = f"local-repo/{package_name}/pkg-meta.json"
            if os.path.exists(meta_file):
                with open(meta_file, "r") as f:
                    meta = json.load(f)
                group_id = "com.example"
                artifact_id = meta["name"]
                version = meta["version"]
            else:
                print(f"Package not found: {package_name}")
                return

        # Resolve transitive dependencies
        resolve_transitive_dependencies(meta, graph)

        graph.save_lockfile()

        # Download JAR if from Maven
        if package_name.count(":") == 2:
            download_jar(group_id, artifact_id, version)

        update_pom()

        print(f"Package installed: {group_id}:{artifact_id}:{version}")
    except ValueError as e:
        print(f"Installation failed: {e}")

def uninstall_command(package_name):
    graph.remove_package(package_name)
    graph.save_lockfile()
    print(f"Package uninstalled: {package_name}")

def update_command():
    graph.save_lockfile()
    print("Dependencies updated.")

def list_command():
    if not graph.installed_packages:
        print("No packages installed.")
    else:
        print("Installed packages:")
        for name, data in graph.installed_packages.items():
            print(f"{name} {data['version']}")

def search_maven_central(query):
    url = f"https://search.maven.org/solrsearch/select?q={urllib.parse.quote(query)}&rows=20&wt=json"
    try:
        with urllib.request.urlopen(url) as response:
            data = json.loads(response.read().decode())
            results = data.get("response", {}).get("docs", [])
            return results
    except Exception as e:
        print(f"Error searching Maven Central: {e}")
        return []

def download_jar(group_id, artifact_id, version):
    jar_url = f"https://repo1.maven.org/maven2/{group_id.replace('.', '/')}/{artifact_id}/{version}/{artifact_id}-{version}.jar"
    jar_path = f"local-repo/{artifact_id}/{artifact_id}.jar"
    os.makedirs(f"local-repo/{artifact_id}", exist_ok=True)
    try:
        urllib.request.urlretrieve(jar_url, jar_path)
        return True
    except Exception as e:
        print(f"Error downloading jar: {e}")
        return False

def search_command(query):
    if not os.path.exists("local-repo"):
        print("No packages available.")
        return

    for pkg_dir in os.listdir("local-repo"):
        meta_file = f"local-repo/{pkg_dir}/pkg-meta.json"
        if os.path.exists(meta_file):
            with open(meta_file, "r") as f:
                meta = json.load(f)
            if query in meta["name"] or query in meta.get("description", ""):
                print(f"{meta['name']} {meta['version']} - {meta.get('description', '')}")

def search_central_command(query):
    results = search_maven_central(query)
    if not results:
        print("No packages found.")
        return
    for result in results:
        version = result.get('v', 'unknown')
        description = result.get('d', '')
        print(f"{result['g']}:{result['a']} {version} - {description}")

def resolve_transitive_dependencies(meta, graph):
    if meta and "dependencies" in meta:
        for dep, ver in meta["dependencies"].items():
            graph.add_package(dep, ver)
            # For Maven packages, fetch POM
            if ":" in dep:
                parts = dep.split(":")
                if len(parts) == 2:
                    dep_group_id = parts[0]
                    dep_artifact_id = parts[1]
                    try:
                        dep_meta = fetch_pom_for_dependency(dep_group_id, dep_artifact_id, ver)
                        resolve_transitive_dependencies(dep_meta, graph)
                    except Exception as e:
                        pass  # If can't fetch, just add direct
    if meta:
        graph.add_package(meta["name"], meta["version"])

def fetch_pom_for_dependency(group_id, artifact_id, version):
    pom_url = f"https://repo1.maven.org/maven2/{group_id.replace('.', '/')}/{artifact_id}/{version}/{artifact_id}-{version}.pom"
    try:
        with urllib.request.urlopen(pom_url) as response:
            pom_content = response.read().decode()
            dependencies = {}
            start = pom_content.find("<dependencies>")
            if start != -1:
                end = pom_content.find("</dependencies>", start)
                deps_section = pom_content[start:end + 15]
                import re
                pattern = r"<dependency>.*?<groupId>(.*?)</groupId>.*?<artifactId>(.*?)</artifactId>.*?<version>(.*?)</version>.*?</dependency>"
                matches = re.findall(pattern, deps_section, re.DOTALL)
                for match in matches:
                    dep_group_id, dep_artifact_id, dep_version = match
                    dependencies[f"{dep_group_id}:{dep_artifact_id}"] = dep_version
            return {"name": artifact_id, "version": version, "dependencies": dependencies}
    except Exception as e:
        return {"name": artifact_id, "version": version, "dependencies": {}}

def run_command(script):
    if not os.path.exists("pkg-meta.json"):
        print("No project metadata found.")
        return

    with open("pkg-meta.json", "r") as f:
        meta = json.load(f)

    if "scripts" in meta and script in meta["scripts"]:
        command = meta["scripts"][script]
        print(f"Running: {command}")
        # TODO: Execute the command
    else:
        print(f"Script not found: {script}")

def main():
    parser = argparse.ArgumentParser(description="Java Package Manager")
    parser.add_argument("command", choices=["init", "install", "uninstall", "update", "list", "search", "search-central", "run"])
    parser.add_argument("arg", nargs="?")

    args = parser.parse_args()

    if args.command == "init":
        init_command()
    elif args.command == "install":
        install_command(args.arg)
    elif args.command == "uninstall":
        uninstall_command(args.arg)
    elif args.command == "update":
        update_command()
    elif args.command == "list":
        list_command()
    elif args.command == "search":
        search_command(args.arg)
    elif args.command == "search-central":
        search_central_command(args.arg)
    elif args.command == "run":
        run_command(args.arg)

if __name__ == "__main__":
    main()
