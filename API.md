# CC Aeronautics — Lua API

All methods are available on the global `subLevel` table on every CC: Tweaked computer.

## Methods

| Method | Returns | Description |
|---|---|---|
| `isPresent()` | `boolean` | Whether the computer is inside a sub-level |
| `getPosition()` | `{x, y, z}` | World position of the sub-level origin |
| `getOrientation()` | `{x, y, z, w}` | Orientation as a quaternion |
| `getEulerAngles()` | `{yaw, pitch, roll}` | Orientation in degrees |
| `getScale()` | `{x, y, z}` | Sub-level scale |
| `getRotationPoint()` | `{x, y, z}` | Rotation pivot point |
| `getVelocity()` | `{x, y, z}` | Linear velocity (m/s) |
| `getAngularVelocity()` | `{x, y, z}` | Angular velocity (rad/s) |
| `getBoundingBox()` | `{minX, minY, minZ, maxX, maxY, maxZ}` | Global AABB |
| `getLastPosition()` | `{x, y, z}` | Position from previous tick |
| `getLastOrientation()` | `{x, y, z, w}` | Orientation from previous tick |
| `getID()` | `string` | Sub-level UUID |
| `getName()` | `string` or `nil` | Display name, if set |
| `getMass()` | `{mass, inverseMass}` | Mass data (server only) |

All methods except `isPresent()` throw `"Computer is not in a sub-level"` when called outside one.

## Example

```lua
if subLevel.isPresent() then
  local pos = subLevel.getPosition()
  local vel = subLevel.getVelocity()
  local angles = subLevel.getEulerAngles()
  print(("Pos: %.1f, %.1f, %.1f"):format(pos.x, pos.y, pos.z))
  print(("Vel: %.2f, %.2f, %.2f"):format(vel.x, vel.y, vel.z))
  print(("Yaw: %.1f"):format(angles.yaw))
end
```
