package net.shlomo1412.cc_aeronautics;

import dan200.computercraft.api.lua.IComputerSystem;
import dan200.computercraft.api.lua.ILuaAPI;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import dev.ryanhcode.sable.companion.math.BoundingBox3dc;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.joml.Quaterniondc;
import org.joml.Vector3dc;

import java.util.Map;
import java.util.Optional;

public class SubLevelAPI implements ILuaAPI {
    private final IComputerSystem computer;

    public SubLevelAPI(IComputerSystem computer) {
        this.computer = computer;
    }

    @Override
    public String[] getNames() {
        return new String[]{"subLevel"};
    }

    private SubLevelAccess getSubLevel() {
        ServerLevel level = computer.getLevel();
        BlockPos pos = computer.getPosition();
        return SableCompanion.INSTANCE.getContaining(level, pos);
    }

    private SubLevelAccess requireSubLevel() throws LuaException {
        SubLevelAccess subLevel = getSubLevel();
        if (subLevel == null) {
            throw new LuaException("Computer is not in a sub-level");
        }
        return subLevel;
    }

    @LuaFunction(mainThread = true)
    public final boolean isPresent() {
        return getSubLevel() != null;
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getPosition() throws LuaException {
        Pose3dc pose = requireSubLevel().logicalPose();
        Vector3dc pos = pose.position();
        return Map.of("x", pos.x(), "y", pos.y(), "z", pos.z());
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getOrientation() throws LuaException {
        Pose3dc pose = requireSubLevel().logicalPose();
        Quaterniondc q = pose.orientation();
        return Map.of("x", q.x(), "y", q.y(), "z", q.z(), "w", q.w());
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getEulerAngles() throws LuaException {
        Pose3dc pose = requireSubLevel().logicalPose();
        Quaterniondc q = pose.orientation();

        // Convert quaternion to Euler angles (yaw/pitch/roll) in degrees
        // Using aerospace convention: yaw (Z), pitch (Y), roll (X)
        double sinrCosp = 2.0 * (q.w() * q.x() + q.y() * q.z());
        double cosrCosp = 1.0 - 2.0 * (q.x() * q.x() + q.y() * q.y());
        double roll = Math.toDegrees(Math.atan2(sinrCosp, cosrCosp));

        double sinp = 2.0 * (q.w() * q.y() - q.z() * q.x());
        double pitch;
        if (Math.abs(sinp) >= 1.0) {
            pitch = Math.toDegrees(Math.copySign(Math.PI / 2.0, sinp));
        } else {
            pitch = Math.toDegrees(Math.asin(sinp));
        }

        double sinyCosp = 2.0 * (q.w() * q.z() + q.x() * q.y());
        double cosyCosp = 1.0 - 2.0 * (q.y() * q.y() + q.z() * q.z());
        double yaw = Math.toDegrees(Math.atan2(sinyCosp, cosyCosp));

        return Map.of("yaw", yaw, "pitch", pitch, "roll", roll);
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getScale() throws LuaException {
        Pose3dc pose = requireSubLevel().logicalPose();
        Vector3dc s = pose.scale();
        return Map.of("x", s.x(), "y", s.y(), "z", s.z());
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getRotationPoint() throws LuaException {
        Pose3dc pose = requireSubLevel().logicalPose();
        Vector3dc rp = pose.rotationPoint();
        return Map.of("x", rp.x(), "y", rp.y(), "z", rp.z());
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getVelocity() throws LuaException {
        SubLevelAccess access = requireSubLevel();
        if (!(access instanceof ServerSubLevel ssl)) {
            throw new LuaException("Velocity data is only available on the server");
        }
        Vector3dc v = ssl.latestLinearVelocity;
        return Map.of("x", v.x(), "y", v.y(), "z", v.z());
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getAngularVelocity() throws LuaException {
        SubLevelAccess access = requireSubLevel();
        if (!(access instanceof ServerSubLevel ssl)) {
            throw new LuaException("Angular velocity data is only available on the server");
        }
        Vector3dc v = ssl.latestAngularVelocity;
        return Map.of("x", v.x(), "y", v.y(), "z", v.z());
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getBoundingBox() throws LuaException {
        BoundingBox3dc bb = requireSubLevel().boundingBox();
        return Map.of(
                "minX", bb.minX(), "minY", bb.minY(), "minZ", bb.minZ(),
                "maxX", bb.maxX(), "maxY", bb.maxY(), "maxZ", bb.maxZ()
        );
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getLastPosition() throws LuaException {
        Pose3dc pose = requireSubLevel().lastPose();
        Vector3dc pos = pose.position();
        return Map.of("x", pos.x(), "y", pos.y(), "z", pos.z());
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getLastOrientation() throws LuaException {
        Pose3dc pose = requireSubLevel().lastPose();
        Quaterniondc q = pose.orientation();
        return Map.of("x", q.x(), "y", q.y(), "z", q.z(), "w", q.w());
    }

    @LuaFunction(mainThread = true)
    public final String getID() throws LuaException {
        return requireSubLevel().getUniqueId().toString();
    }

    @LuaFunction(mainThread = true)
    public final Object getName() throws LuaException {
        String name = requireSubLevel().getName();
        return name != null ? name : null;
    }

    @LuaFunction(mainThread = true)
    public final void setName(Optional<String> name) throws LuaException {
        SubLevelAccess access = requireSubLevel();
        if (!(access instanceof SubLevel sl)) {
            throw new LuaException("Cannot set name on this sub-level");
        }
        sl.setName(name.orElse(null));
    }

    @LuaFunction(mainThread = true)
    public final Map<String, Double> getMass() throws LuaException {
        SubLevelAccess access = requireSubLevel();
        if (!(access instanceof ServerSubLevel ssl)) {
            throw new LuaException("Mass data is only available on the server");
        }
        var massData = ssl.getMassTracker();
        return Map.of("mass", massData.getMass(), "inverseMass", massData.getInverseMass());
    }
}
