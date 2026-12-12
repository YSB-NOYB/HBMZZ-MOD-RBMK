# HBMZZ-RBMK

HBMZZ 的独立 RBMK 附属 mod（不并入 HBMZZ 主 mod）。modid `hbmzzrbmk`。

## 内容

### 1. 棒贴图
以两张手绘底稿（控制棒 / 燃料棒顶盖）为模板重绘，覆盖 NTM 同名贴图，覆盖全部衍生列：

- 控制棒（多色）：`rbmk_control` + `_red` / `_yellow` / `_green` / `_blue` / `_purple`
- 控制棒列顶：`rbmk_control_top` / `_auto_top` / `_mod_top` / `_reasim_top` / `_reasim_auto_top`
- 燃料顶盖（慢化同款）：`rbmk_element_cover_top` / `_mod_cover_top` / `_reasim_cover_top` / `_reasim_mod_cover_top`

### 2. 控制棒 level 表现
NTM 的控制棒有两层动画：`level` 以 `speed=0.00277/tick` 约 18 秒滑到位，渲染再用
`lastLevel + (level-lastLevel)*partialTicks` 做帧间平滑。本 mod 把 `level` 与 `lastLevel`
每 tick 钉成 `targetLevel`，两层一起消掉——**可以拔出，但没有动画**，设一次深度棒立刻到位。
两侧都做，画面与服务端一致；用反射读写 NTM 的 public 字段，NTM 缺席时静默跳过。

## 构建

```bash
./gradlew build --offline
```

产物在 `build/libs/hbmzz-rbmk-<version>.jar`。

## 许可
与上游一致，GPL-3.0。贴图派生自 HBM's Nuclear Tech Mod（GPL-3.0）。
