import fs from "node:fs/promises";
import path from "node:path";

const root = process.cwd();
const siteRoot = path.join(root, "site");
const vitepressRoot = path.join(siteRoot, ".vitepress");
const generatedRoot = path.join(vitepressRoot, "generated");

const sections = [
  { name: "基础篇", includeTutorialDir: true },
  { name: "进阶篇", includeTutorialDir: true },
  { name: "高级篇", includeTutorialDir: true },
  { name: "企业开发篇", includeTutorialDir: true },
  { name: "框架生态篇", includeTutorialDir: true },
  { name: "性能优化篇", includeTutorialDir: true },
  { name: "设计模式篇", includeTutorialDir: true }
];

async function ensureDir(dir) {
  await fs.mkdir(dir, { recursive: true });
}

async function cleanGeneratedSections() {
  await ensureDir(siteRoot);
  const entries = await fs.readdir(siteRoot, { withFileTypes: true }).catch(() => []);
  for (const entry of entries) {
    if (entry.name === ".vitepress") continue;
    const target = path.join(siteRoot, entry.name);
    await fs.rm(target, { recursive: true, force: true });
  }
}

function parseLesson(fileName) {
  const baseName = fileName.replace(/\.md$/i, "");
  const numericPrefix = Number.parseInt(baseName.split("-")[0], 10);
  const label = baseName.replace(/^\d+-/, "");
  return {
    fileName,
    baseName,
    order: Number.isNaN(numericPrefix) ? Number.MAX_SAFE_INTEGER : numericPrefix,
    label
  };
}

async function copyTutorials() {
  const sidebar = [];
  const nav = [{ text: "首页", link: "/" }];

  for (const section of sections) {
    const sourceDir = path.join(root, section.name, "教程");
    const destinationDir = path.join(siteRoot, section.name, "教程");
    await ensureDir(destinationDir);

    const sourceFiles = (await fs.readdir(sourceDir))
      .filter((name) => name.endsWith(".md"))
      .map(parseLesson)
      .sort((a, b) => a.order - b.order || a.baseName.localeCompare(b.baseName, "zh-CN"));

    for (const file of sourceFiles) {
      const sourcePath = path.join(sourceDir, file.fileName);
      const destinationPath = path.join(destinationDir, file.fileName);
      const content = await fs.readFile(sourcePath, "utf8");
      await fs.writeFile(destinationPath, sanitizeMarkdown(content), "utf8");
    }

    const items = sourceFiles.map((file) => ({
      text: `${String(file.order).padStart(2, "0")} ${file.label}`,
      link: `/${section.name}/教程/${file.baseName}`
    }));

    if (items.length > 0) {
      nav.push({
        text: section.name,
        link: items[0].link
      });
    }

    sidebar.push({
      text: section.name,
      collapsed: section.name !== "基础篇",
      items
    });
  }

  return { nav, sidebar };
}

function renderHomePage() {
  return `# Java 学习路线

系统化 Java 教程站，当前仅发布各分册的 \`教程\` 内容，不包含练习和答案。

## 学习建议

1. 先按顺序阅读基础篇、进阶篇和高级篇。
2. 企业开发篇与框架生态篇适合在 Java SE 核心打稳之后继续。
3. 性能优化篇和设计模式篇更适合带着项目经验回看。

## 当前收录

- 基础篇
- 进阶篇
- 高级篇
- 企业开发篇
- 框架生态篇
- 性能优化篇
- 设计模式篇

## 说明

- 本站内容由仓库中的 Markdown 自动同步生成。
- 当前不公开 \`练习\` 和 \`答案\` 目录。
- 如果后续你要把实战项目篇也并入网站，可以在构建脚本中继续扩展。
`;
}

function renderNavigationModule(nav, sidebar) {
  return `export const nav = ${JSON.stringify(nav, null, 2)};\n\nexport const sidebar = ${JSON.stringify(sidebar, null, 2)};\n`;
}

function sanitizeMarkdown(content) {
  const lines = content.split(/\r?\n/);
  let inFence = false;

  return lines
    .map((line) => {
      if (line.trimStart().startsWith("```")) {
        inFence = !inFence;
        return line;
      }

      if (inFence) {
        return line;
      }

      return line.replace(/</g, "&lt;").replace(/>/g, "&gt;");
    })
    .join("\n");
}

async function main() {
  await ensureDir(vitepressRoot);
  await ensureDir(generatedRoot);
  await cleanGeneratedSections();
  const { nav, sidebar } = await copyTutorials();
  await fs.writeFile(path.join(siteRoot, "index.md"), renderHomePage(), "utf8");
  await fs.writeFile(
    path.join(generatedRoot, "navigation.mjs"),
    renderNavigationModule(nav, sidebar),
    "utf8"
  );
  console.log("Prepared VitePress site content.");
}

await main();
