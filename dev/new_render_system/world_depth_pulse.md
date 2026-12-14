# 世界表面脉冲

要从玩家脚下发出一次扫描，在 `apoli:active_self` 的 `entity_action` 中使用：

```json
{
  "type": "shape-shifter-curse:world_depth_pulse",
  "shader": "shape-shifter-curse:depth_scan",
  "duration": 32,
  "range": 24
}
```

`duration` 以游戏刻为单位，`range` 是结束时的半径（方块）。中心固定在触发位置；同一玩家再次触发会替换当前脉冲。未配置实体动作时仍在客户端直接绘制，只对本地玩家可见。

## 让实体随扫描环逐个显现

梅花鹿第 2、3 阶段共用 `form_sika_deer_3_depth_scan`。扫描默认关闭，按主动能力键 1 开启时发出第一圈，此后每 60 tick 扫描一次。再按一次停止发出新扫描环，已发出的环和标注自然结束。第 3 阶段按住主动能力键 2 进行鹿角格挡。

开关由 `apoli:toggle` 控制。每 tick 检查开关和计时器，开启时用 `rising_action` 清除上次扫描剩余的冷却。只有计时器归零才执行范围查询，并重新计时 60 tick。

默认的 `entity_markers.json` 覆盖 Minecraft 1.20.1 的全部 79 种原版生物。红色槽位 1 标注 `SpawnGroup.MONSTER` 中的怪物，以及鹿的捕食者（狼、北极熊和模组的 `shape-shifter-curse:t_wolf`）；绿色槽位 2 标注其余原版生物，包括村民、铁傀儡和雪傀儡。颜色按实体类型决定，不随当前攻击目标变化。

测试 Power `form_original_shifter_depth_scan` 仍用键 1 单次触发，冷却 40 tick。它与梅花鹿共用以下扫描动作：

```json
{
  "type": "shape-shifter-curse:world_depth_pulse",
  "shader": "shape-shifter-curse:depth_scan",
  "duration": 32,
  "range": 24,
  "bientity_condition": {
    "type": "apoli:target_condition",
    "condition": { "type": "apoli:living" }
  },
  "bientity_action": {
    "type": "shape-shifter-curse:show_entity_marker",
    "slot": [1, 2],
    "ticks": 60
  }
}
```

配置 `bientity_action` 后，服务端在施放时仅查询一次球形范围，排除施放者、死亡实体和旁观者，并检查可选的 `bientity_condition`。距离按施放者和目标当时的三维位置计算。每只目标的延迟为 `ceil(距离 × duration / range)` 游戏刻；上例中，6、12、24 格对应 8、16、32 tick。施放后移动不改变时间，也不追加后来进入范围的实体。再次施放会取消上轮尚未执行的动作；已显示的标注继续独立计时。

到时由服务端执行一次动作，actor 是施放者，target 是被扫到的实体。已死亡、离开当前世界或卸载的目标会跳过。作为双实体动作，`show_entity_marker` 只让施放者看到该目标，`slot` 可以是单个槽号或数组，仍按资源包中的实体类型匹配。每只目标从客户端收到标注时开始计时，扫描延迟不占用显示时长。扫描环与标注沿用同一个世界渲染后的合成流程。

要对扫过的实体执行普通实体动作，用 `apoli:target_action` 包装；要同时标注和执行其他动作，使用 `apoli:and` 组合双实体动作。例如，把上例的 `bientity_action` 替换为：

```json
{
  "type": "apoli:and",
  "actions": [
    { "type": "shape-shifter-curse:show_entity_marker", "slot": 1, "ticks": 60 },
    {
      "type": "apoli:target_action",
      "action": {
        "type": "apoli:apply_effect",
        "effect": { "effect": "minecraft:slowness", "duration": 40, "amplifier": 0 }
      }
    }
  ]
}
```

上例的缓慢作用于所有通过 `bientity_condition` 的目标；槽位只筛选标注，不筛选其他动作。

## 换一种表面效果

沿用 `assets/shape-shifter-curse/shaders/core/world_depth_pulse.vsh`，为新片元着色器添加 program JSON，并在 `WorldDepthPulse.register()` 的 core shader 回调中按 ID 注册到 `shaders`。然后在 power 里引用新 ID 即可，不必再添加渲染事件或 Mixin。

片元程序接收 `Sampler0`（同帧世界深度）、`InvViewProj`（反投影至相机相对坐标）、`Origin`（同一坐标系下的施放点）和 `Radius`（当前半径）。以 `depth_scan.fsh` 为起点，保留深度重建与手部遮挡，改变颜色、透明度和受影响的表面范围。输出直接混合到世界画面；需要读取场景颜色的扭曲或模糊不属于这个绘制接口。

## 给一类实体加穿墙标注

也可以脱离扫描波，作为普通实体动作使用。下面的 action 让玩家在接下来 60 tick 内看到第 1 类实体的标注。要同时显示多类，在 `apoli:and` 中依次启用各槽位。

```json
{ "type": "shape-shifter-curse:show_entity_marker", "slot": 1, "ticks": 60 }
```

客户端资源包的 `assets/shape-shifter-curse/entity_markers.json` 决定每个槽位匹配哪些实体类型、显示什么颜色。高优先级资源包可替换整张表，F3+T 后生效。例如：

```json
{
  "slots": [
    { "id": 1, "entities": ["minecraft:creeper", "minecraft:zombie"], "color": "#FF5353", "opacity": 0.66 },
    { "id": 2, "entities": ["minecraft:cow"], "color": "#48EBC4", "opacity": 0.66 }
  ]
}
```

- 槽号为 **1–16**，0 保留给背景。实体名用注册 ID，不用显示名。颜色用六位 HEX（`#RRGGBB`）；可选的 `opacity` 从 0（透明）到 1（不透明），默认 1。旧资源包的八位颜色仍可用，同时指定 `opacity` 时以它为准。未安装的实体类型不参与匹配。
- 两种标注都用 `ticks` 指定持续时间，按客户端世界的游戏刻递减，不受渲染帧率影响。正常每秒 20 tick，`"ticks": 60` 约为 3 秒。旧配置需将 `frames` 改为 `ticks`，并按期望时长调整数值。
- 同一槽再次触发会重新计时；各槽独立结束。同一实体匹配多个已启用槽时，较小槽号优先。
- 标注对客户端已加载、在渲染距离和视锥内、提供模型轮廓层的实体生效，包括墙后实体。标注之间按模型深度遮挡。不会改实体的队伍、发光状态，也不会让旁观者看见标注。
