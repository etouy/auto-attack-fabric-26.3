# Auto Attack 3.3.17 — Minecraft 26.3 / Fabric 适配版

原项目：[Tee_Six / Auto Attack Mod (Fabric)](https://www.curseforge.com/minecraft/mc-mods/auto-attack-mod-fabric)（MIT 协议）。
本仓库是非官方移植版：功能逻辑保持与原 1.21.11 版本一致，只重写了构建配置与发生变化的客户端 API。

## 目标环境

| 项目 | 版本 |
| --- | --- |
| Minecraft | 26.3 |
| Fabric Loader | >= 0.20.1 |
| Fabric API | 0.170.0+26.3（运行时需要） |
| Java | 25 |
| Gradle | 9.9.4（Wrapper 自动下载） |
| Fabric Loom | 1.20.2 |

## 做了什么适配

1. **构建链迁移**：Minecraft 26.x 起官方发布未混淆的 jar，Loom 不再使用 intermediary / Yarn 映射，改用 `net.fabricmc.fabric-loom` 插件并去掉 `mappings` 依赖；Java 版本提升到 25（`options.release = 25`）。
2. **类名/方法名切换为官方名**：`MinecraftClient` → `Minecraft`、`options.attackKey` → `options.keyAttack`、`getAttackCooldownProgress(0)` → `getAttackStrengthScale(0)` 等。
3. **挥手 API 变化**：26.3 移除了 `LivingEntity.swing(InteractionHand)` 与 `ServerboundSwingPacket`。攻击挥手改为物品的 `SwingAnimation` 组件驱动：
   - `player.swing(InteractionHand.MAIN_HAND, stack.getAttackAnimation(), false)`
   - `player.connection.send(ServerboundPunchPacket.INSTANCE)`
   - 这与原版 `Minecraft.startAttack()` 在 26.3 中的攻击收尾流程一致。

其余逻辑（按住攻击键、攻击冷却 >= 1、未使用物品、准星命中实体且实体存活/可攻击时调用 `gameMode.attack`）与原版完全相同。

## 通过 GitHub Actions 云编译（不需要在本机安装 Java/Gradle）

1. 在 GitHub 新建一个空仓库。
2. 把本文件夹（`AutoAttack-26.3`）**里面的全部内容**上传到仓库根目录：`build.gradle`、`settings.gradle`、`gradle.properties`、`gradlew`、`gradlew.bat`、`gradle/`、`src/`、`.github/`、`.gitignore`、`README.md`。
   - 网页端操作：进入仓库 → `Add file` → `Upload files` → 全选解压后文件夹里的内容拖入 → `Commit changes`。
   - 注意：`.github/workflows/build.yml` 必须位于仓库根下的 `.github/workflows/`，否则不会触发。
   - 如果网页上传漏掉了 `.github`：进入仓库的 `Actions` 标签 → `New workflow` → `set up a workflow yourself` → 粘贴本仓库 `.github/workflows/build.yml` 的内容并提交。
3. 推送后，`Actions` 标签页会自动运行 `build` 工作流（也可以在 `build` 页面点 `Run workflow` 手动触发）。
4. 等待 `build` 成功（绿色对勾）后，点进该次运行，在页面底部 `Artifacts` 下载 `AutoAttack-26.3.zip`。
5. 解压后得到 `autoattack-3.3.17+26.3.jar`（`-sources.jar` 不需要），放入 `mods/` 即可。

> 依赖 Fabric API：在 26.3 + Fabric 客户端里还需要安装 Fabric API `0.170.0+26.3`（或与之兼容的 26.3 版本）。

## 已构建好的成品

与项目文件夹同级的 `T6-AutoAttack-3.3.17_Fabric-26.3.jar` 是直接编译打包好的成品，可直接放入 `mods/` 测试，无需本机构建或云编译。

- 编译方式：JDK 25 `javac`，classpath 为官方 Minecraft 26.3 client jar、Fabric Loader 0.20.1、Fabric API 0.170.0+26.3（模块化 jar）、jspecify 1.0.0、fastutil 8.5.18。
- 打包方式：`jar --create` 手动组装（`com/tee_six/autoattack/AutoAttack.class`、`fabric.mod.json`、`assets/autoattack/icon.png`）。Minecraft 26.x 未混淆，因此不需要重映射步骤。
- 已用 `javap` 逐条确认字节码中引用的 26.3 API 签名全部存在（`Minecraft.options.keyAttack`、`LocalPlayer.getAttackStrengthScale`、`LocalPlayer.swing(InteractionHand, SwingAnimation, boolean)`、`ServerboundPunchPacket.INSTANCE`、`ClientPacketListener.send(Packet)` 等）。

## 验证记录

- 已用 JDK 25 的 `javac`，基于官方 Minecraft 26.3 client jar、Fabric Loader 0.20.1 与 Fabric API 0.170.0+26.3 的类，**编译通过**（0 错误）。
- 未在真实 Minecraft 26.3 客户端里进游戏实测；如运行异常，把日志发给适配者排查。
- 如果 Gradle/Loom 1.20.2 报告兼容问题，可把 `gradle.properties` 中的 `loom_version` 改成 `1.20-SNAPSHOT`（Fabric 官方 26.3 示例模组使用的版本）后重新运行工作流。
