package com.createredline.config;

import com.createredline.content.turbine.SteamRedlinerBlockEntity;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/** Server config so pack devs (ATM team) can rebalance per pack without a rebuild. */
public final class RedlineConfig {
    public static final Server SERVER;
    public static final ModConfigSpec SERVER_SPEC;
    public static final Client CLIENT;
    public static final ModConfigSpec CLIENT_SPEC;

    static {
        Pair<Server, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(Server::new);
        SERVER = pair.getLeft();
        SERVER_SPEC = pair.getRight();
        Pair<Client, ModConfigSpec> client = new ModConfigSpec.Builder().configure(Client::new);
        CLIENT = client.getLeft();
        CLIENT_SPEC = client.getRight();
    }

    private RedlineConfig() {}

    /** Safe outside a world (e.g. Ponder opened from the title screen), where server config isn't loaded. */
    public static int beltMaxItemRpm() {
        return SERVER_SPEC.isLoaded() ? SERVER.beltMaxItemRpm.get() : 256;
    }

    /** Same guard as above: machines also tick in Ponder scenes, where there is no server config. */
    public static boolean uncapMachineSpeeds() {
        return SERVER_SPEC.isLoaded() && SERVER.uncapMachineSpeeds.get();
    }

    public static final class Server {
        public final ModConfigSpec.IntValue tierMultiplier;
        public final ModConfigSpec.BooleanValue strictAttachment;

        public final ModConfigSpec.DoubleValue turbineMultiplier;
        public final ModConfigSpec.IntValue turbineOutputRpm;
        public final ModConfigSpec.IntValue turbineWaterPerTick;
        public final ModConfigSpec.IntValue beltMaxItemRpm;
        public final ModConfigSpec.BooleanValue uncapMachineSpeeds;

        Server(ModConfigSpec.Builder b) {
            b.push("tiers");
            tierMultiplier = b
                    .comment("Each tier's RPM cap = Create's maxRotationSpeed * tierMultiplier^tierIndex.",
                            "Default 4 gives 256 -> 1024 -> 4096 -> 16384.")
                    .defineInRange("tierMultiplier", 4, 2, 16);
            strictAttachment = b
                    .comment("If true, a gear/gearbox only links axially to shafts of its own tier or higher.",
                            "Cog-to-cog meshing is never tier-gated (speed caps still apply).")
                    .define("strictAttachment", true);
            b.pop();

            b.push("belts");
            beltMaxItemRpm = b
                    .comment("Belts built on tiered shafts carry rotation at their tier's speed, but items on any belt move",
                            "at most this fast (RPM-equivalent). Above 480 items move >1 block/tick and can skip funnels,",
                            "tunnels and belt processing, so that is the hard limit.")
                    .defineInRange("maxItemRpm", 256, 16, 480);
            b.pop();

            b.push("machines");
            uncapMachineSpeeds = b
                    .comment("Create's machines run at any network speed, but most stop working faster somewhere around",
                            "250-512 RPM. If true, the press, deployer, mechanical crafter, mechanical arm, saw and crushing",
                            "wheels keep speeding up until they finish a step every tick. Speeds below Create's limits are",
                            "unaffected. Pistons, gantries and pulleys stay capped: faster contraptions clip through blocks.",
                            "With Create: Aeroworks, a gyroscope above its reference RPM counts as several gyros toward its",
                            "ship's stabilization capacity. Its control strength stays at Aeroworks' tuned maximum.")
                    .define("uncapSpeeds", false);
            b.pop();

            b.push("steamRedliner");
            turbineMultiplier = b
                    .comment("Steam Redliner capacity = this * what steam engines on the same 3x3x3 boiler produce.",
                            "That baseline is computed from Create's own boiler rules and steam engine config",
                            "(98,304 SU with default Create settings), so it follows any changes a pack makes there.")
                    .defineInRange("multiplier", 4.0, 0.1, 64.0);
            turbineOutputRpm = b
                    .comment("Output speed of a Steam Redliner with a plain (untiered) rotor. Tiered rotors output at the first",
                            "speed step their cog is needed for (512 / 2048 / 8192 by default). Capacity in SU is the same for all.")
                    .defineInRange("outputRpm", 256, 16, 16384);
            turbineWaterPerTick = b
                    .comment("Water (mB) the Steam Redliner consumes from the tank per tick while running.")
                    .defineInRange("waterPerTick", 200, 0, 100000);
            b.pop();
        }

        public long turbineCapacitySU() {
            return (long) (SteamRedlinerBlockEntity.steamEngineBaselineSU() * turbineMultiplier.get());
        }
    }

    public static final class Client {
        public final ModConfigSpec.IntValue maxVisualRpm;

        Client(ModConfigSpec.Builder b) {
            maxVisualRpm = b
                    .comment("Parts spinning faster than this are drawn at this speed (they glow instead).",
                            "Cosmetic only. 0 disables the clamp.")
                    .defineInRange("maxVisualRpm", 256, 0, 65536);
        }
    }
}
