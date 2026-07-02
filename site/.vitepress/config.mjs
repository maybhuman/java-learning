import { defineConfig } from "vitepress";
import { nav, sidebar } from "./generated/navigation.mjs";

export default defineConfig({
  title: "Java Learning",
  description: "Systematic Java tutorials from basics to advanced topics",
  lang: "zh-CN",
  cleanUrls: true,
  themeConfig: {
    siteTitle: "Java Learning",
    nav,
    sidebar,
    search: {
      provider: "local"
    },
    outline: {
      level: [2, 3],
      label: "本页目录"
    },
    docFooter: {
      prev: "上一课",
      next: "下一课"
    },
    socialLinks: []
  },
  head: [
    ["meta", { name: "theme-color", content: "#0f172a" }]
  ]
});
