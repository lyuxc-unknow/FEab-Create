# EFab Create Compat

为 Minecraft 1.21.1 的 [EFab](https://www.curseforge.com/minecraft/mc-mods/efab) 与 Create 提供机械动力兼容。

EFab Create Compat 添加了可加入 EFab 多方块结构的“动力接口”，让 EFab 配方能够要求指定的 Create 转速和可用应力容量。配方运行时，应力需求会成为 Create 动力网络中的真实负载，而不只是一个静态条件判断。

> 顺便一提：如果暂时不想写魔改配方，也可以一本正经地把动力接口当作全向齿轮箱使用——兼容模组偶尔也需要发展一点副业。

## 主要功能

- 在 EFab 配方中添加最低转速要求。
- 在 EFab 配方中添加最低可用应力容量要求。
- 配方运行时真实占用 Create 网络应力，停止或中断后自动释放。
- 同一 EFab 结构中的多个独立动力网络可以共同承担应力需求。
- 按动力网络去重，避免同一网络通过多个动力接口被重复计算。
- 动力接口六面均可连接 Create 传动部件，并以 1:1 传递动力。
- 六面的传动轴使用 Create 原生角度算法渲染，可与传动杆、齿轮箱及手摇曲柄保持对齐。
- 动力接口可作为 Create 锅炉热源：每 32 RPM 提供一级热量，最高四级。
- 支持 Jade 和 The One Probe 显示转速、应力容量与过载状态。
- 提供 KubeJS、CraftTweaker 和原生 JSON 配方需求支持。

## 游戏版本与依赖

| 项目 | 版本 |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.0 或更高版本 |
| EFab | 0.3.6 或更高版本 |
| Create | 6.0.0 或更高版本 |
| Java | 21 |

以下模组按实际用途安装：

- KubeJS：使用 JavaScript 添加或修改配方时需要。
- CraftTweaker：使用 ZenScript 添加或修改配方时需要。
- Jade / The One Probe：用于显示动力接口的运行信息。
- JEI：推荐安装，用于查看 EFab 配方和需求。

## 安装

1. 安装 Minecraft 1.21.1 与对应版本的 NeoForge。
2. 安装 EFab、Create 以及它们各自的依赖。
3. 将 EFab Create Compat 的 JAR 文件放入 `mods` 目录。
4. 如果需要脚本魔改，再安装 KubeJS 或 CraftTweaker。

客户端和服务端需要安装相同版本的本模组。

## 动力接口

动力接口的注册名为：

```text
efabcreate:kinetic_interface
```

默认 EFab 配方：

```text
S C S
C B C
S C S
```

- `S`：`create:shaft`
- `C`：`create:cogwheel`
- `B`：`efab:base`
- 配方等级：`steam`
- 制作时间：100 tick

将动力接口放入 EFab 识别到的制作区域，并通过任意一面连接 Create 动力网络。动力接口本身是 Create 动力网络的真实节点，因此可以同时承担以下工作：

- 向 EFab 配方提供转速信息。
- 向 EFab 配方提供网络总容量和剩余容量信息。
- 在配方运行期间向网络施加实际应力负载。
- 在六个方向之间继续传递动力。

### 需求语义

| 需求 | 含义 |
| --- | --- |
| `rotationSpeed` | 检查动力接口的绝对转速是否达到最低 RPM；网络过载时失败。 |
| `kineticStress` | 检查网络剩余应力容量是否足够；成功运行后会真实占用对应数量的 SU。 |

`kineticStress(128)` 表示配方需要至少 128 SU 的剩余容量。配方运行期间，Create 网络会增加 128 SU 的应力占用；配方停止、完成或中断后，该负载会自动释放。

## 配方阶段

需求可以在三个 EFab 阶段执行：

| 阶段 | 脚本值 | 执行时机 |
| --- | --- | --- |
| 开始 | `start` | 计时制作开始时执行一次。 |
| 持续 | `tick` | 制作进度推进时持续执行，适合转速与应力需求。 |
| 完成 | `finish` | 消耗输入并插入输出前执行一次。 |

阶段名称不区分大小写。没有显式指定阶段时，EFab Create Compat 使用 `tick`。

## KubeJS 使用方法

服务器脚本放入：

```text
kubejs/server_scripts/*.js
```

EFab 提供以下配方入口：

```js
event.recipes.addShaped(output, matrix)
event.recipes.addShapeless(output, ingredients)
```

原生 Schema 名称也可以使用：

```js
event.recipes.efab.add_shaped(output, matrix)
event.recipes.efab.add_shapeless(output, ingredients)
```

### KubeJS 构建器方法

| 方法 | 作用 |
| --- | --- |
| `.time(ticks)` | 设置制作时间，必须大于 0。 |
| `.tier(name)` | 设置 EFab 配方等级。 |
| `.fePerTick(fe)` | 设置每 tick 的 FE 消耗。 |
| `.fluid('500x minecraft:water')` | 添加流体需求。 |
| `.fluid('minecraft:water', 500)` | 使用流体 ID 和数量添加需求。 |
| `.rotationSpeed(minRpm)` | 添加 `tick` 阶段的最低转速需求。 |
| `.kineticStress(minSu)` | 添加 `tick` 阶段的应力容量需求和实际负载。 |
| `.requirement(json)` | 添加带显式阶段的原始 EFab 需求。 |
| `.id(id)` | 设置配方 ID，强烈建议始终填写。 |

有效的 EFab 等级包括：

```text
gearbox, steam, liquid, fe, computing, mana,
upgrade_magic, upgrade_armory, upgrade_power, upgrade_digital
```

### KubeJS：完整有序配方

```js
ServerEvents.recipes(event => {
  event.recipes.addShaped(
    'minecraft:diamond',
    [
      ['minecraft:coal', 'minecraft:iron_ingot'],
      ['', 'minecraft:redstone']
    ]
  )
    .time(200)
    .tier('steam')
    .rotationSpeed(64)
    .kineticStress(128)
    .id('example:efab_create_diamond')
})
```

这个配方要求：

- EFab `steam` 等级。
- 至少 64 RPM。
- 至少 128 SU 剩余容量。
- 制作期间实际占用 128 SU。
- 制作时间为 200 tick。

有序配方矩阵最大为 3×3。空格可以写成 `''` 或 `null`。

### KubeJS：完整无序配方

```js
ServerEvents.recipes(event => {
  event.recipes.addShapeless(
    'minecraft:emerald',
    [
      'minecraft:lapis_lazuli',
      'minecraft:gold_ingot'
    ]
  )
    .time(100)
    .tier('gearbox')
    .fePerTick(20)
    .fluid('250x minecraft:water')
    .rotationSpeed(32)
    .kineticStress(64)
    .id('example:efab_create_emerald')
})
```

### KubeJS：显式指定阶段

便捷方法 `.rotationSpeed()` 和 `.kineticStress()` 固定使用 `tick` 阶段。如需使用 `start` 或 `finish`，请使用原始需求 JSON：

```js
ServerEvents.recipes(event => {
  event.recipes.addShapeless(
    'minecraft:nether_star',
    [
      'minecraft:diamond',
      'minecraft:blaze_rod'
    ]
  )
    .time(400)
    .tier('steam')
    .requirement({
      type: 'efabcreate:rotation_speed',
      phase: 'start',
      min_speed: 128
    })
    .requirement({
      type: 'efabcreate:kinetic_stress',
      phase: 'finish',
      min_stress: 256
    })
    .id('example:efab_create_nether_star')
})
```

原始需求格式：

```js
{
  type: 'efabcreate:rotation_speed',
  phase: 'tick',
  min_speed: 64
}
```

```js
{
  type: 'efabcreate:kinetic_stress',
  phase: 'tick',
  min_stress: 128
}
```

所有最低值必须大于或等于 0。使用负值会使配方重载失败并给出校验错误。

## CraftTweaker 使用方法

ZenScript 文件放入：

```text
scripts/*.zs
```

EFab 提供以下全局入口：

```zenscript
EFabRecipe.addShaped(output, matrix)
EFabRecipe.addShaped(recipeName, output, matrix)
EFabRecipe.addShapeless(output, ingredients)
EFabRecipe.addShapeless(recipeName, output, ingredients)
```

建议始终传入唯一的 `recipeName`，便于日志排查和后续覆盖。

### CraftTweaker 构建器方法

| 方法 | 作用 |
| --- | --- |
| `.time(ticks)` | 设置制作时间。 |
| `.tier(name)` | 添加一个 EFab 等级。 |
| `.tiers([nameA, nameB])` | 添加多个可用等级。 |
| `.fePerTick(fe)` | 设置每 tick 的 FE 消耗。 |
| `.fluid(<fluid:id> * amount)` | 添加流体需求。 |
| `.rotationSpeed(minRpm)` | 添加 `tick` 阶段最低转速需求。 |
| `.rotationSpeed(phase, minRpm)` | 添加指定阶段的最低转速需求。 |
| `.kineticStress(minSu)` | 添加 `tick` 阶段应力需求。 |
| `.kineticStress(phase, minSu)` | 添加指定阶段的应力需求。 |

### CraftTweaker：完整有序配方

```zenscript
EFabRecipe.addShaped("example_ct_diamond", <item:minecraft:diamond>, [
    [<item:minecraft:coal>, <item:minecraft:iron_ingot>],
    [<item:minecraft:redstone>]
])
    .time(200)
    .tier("steam")
    .rotationSpeed(64)
    .kineticStress(128);
```

### CraftTweaker：完整无序配方

```zenscript
EFabRecipe.addShapeless("example_ct_emerald", <item:minecraft:emerald>, [
    <item:minecraft:lapis_lazuli>,
    <item:minecraft:gold_ingot>
])
    .time(100)
    .tiers(["gearbox", "steam"])
    .fePerTick(20)
    .fluid(<fluid:minecraft:water> * 250)
    .rotationSpeed("tick", 32)
    .kineticStress("tick", 64);
```

### CraftTweaker：不同执行阶段

```zenscript
EFabRecipe.addShapeless("example_ct_phases", <item:minecraft:nether_star>, [
    <item:minecraft:diamond>,
    <item:minecraft:blaze_rod>
])
    .time(400)
    .tier("steam")
    .rotationSpeed("start", 128)
    .kineticStress("finish", 256);
```

阶段名称不区分大小写，因此 `"tick"`、`"TICK"` 和 `"Tick"` 都有效。非法阶段名称或负数需求会使脚本加载失败，并在 `logs/crafttweaker.log` 中给出错误。

## 原生数据包需求格式

需求也可以直接写入 `efab:grid` 配方的 `requirements` 数组：

```json
{
  "type": "efab:grid",
  "ingredients": [
    { "item": "minecraft:redstone" }
  ],
  "result": {
    "id": "minecraft:glowstone_dust"
  },
  "tiers": ["gearbox"],
  "time": 100,
  "requirements": [
    {
      "type": "efabcreate:rotation_speed",
      "phase": "tick",
      "min_speed": 32
    },
    {
      "type": "efabcreate:kinetic_stress",
      "phase": "tick",
      "min_stress": 64
    }
  ]
}
```

具体的有序、无序字段结构以当前 EFab 版本为准。

## 常见问题

### 为什么配方识别不到动力？

确认动力接口位于 EFab 当前识别的制作区域内，并且已经连接到正在运行且未过载的 Create 动力网络。

### 为什么有转速但应力需求仍然失败？

转速与剩余容量是两个独立条件。动力网络可能仍在转动，但剩余 SU 不足，或者已经进入过载状态。

### 多个动力接口会重复计算同一个网络吗？

不会。处于同一 Create 动力网络的接口会按网络 ID 去重。

### 可以连接多个不同动力网络吗？

可以。EFab 制作区域内的不同动力网络可以共同提供剩余应力容量，配方负载会按可用容量分配。

### 为什么配方结束后应力不是同一瞬间消失？

动力接口使用一个很短的超时来识别配方停止或中断，通常会在约 3 tick 后释放负载，以避免不同方块实体 tick 顺序造成负载闪烁。

## 整合包使用许可

任何人都可以将 EFab Create Compat 加入任何整合包，无需提前申请，也无需单独获得授权，包括但不限于：

- 公开或私人整合包。
- CurseForge、Modrinth 或其他平台发布的整合包。
- 私人服务器、公开服务器和活动服务器。
- 免费或符合相关平台规则的商业化整合包。

你可以随整合包分发本模组。注明项目名称和来源链接会很受欢迎，但不是强制要求。请同时遵守 Minecraft、NeoForge、EFab、Create 以及发布平台各自的许可和使用条款。

## 开发构建

需要 Java 21：

```bash
./gradlew build
```

Windows：

```powershell
.\gradlew.bat build
```

生成的 JAR 位于：

```text
build/libs/
```

## 许可证

本项目采用 [MIT License](LICENSE)。你可以依照许可证自由使用、修改、分发和集成本项目。
