from pathlib import Path

root = Path(__file__).parent
files = [root / "pom.xml", *sorted((root / "src").rglob("*.java")), *sorted((root / "src").rglob("*.xml"))]
with (root / "Study Notes.md").open("a", encoding="utf-8") as out:
    out.write("\n## Complete project files\n\n")
    for file in files:
        language = "java" if file.suffix == ".java" else "xml"
        out.write(f"### {file.relative_to(root).as_posix()}\n\n```{language}\n")
        out.write(file.read_text(encoding="utf-8"))
        out.write("```\n\n")
