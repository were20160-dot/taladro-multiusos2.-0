package example;

import arc.Core;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.util.*;
import mindustry.Vars;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.mod.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.*;
import mindustry.world.blocks.production.*;

import static mindustry.type.ItemStack.*;

public class ExampleJavaMod extends Mod {

    public static Block taladroMultiusos;

    public ExampleJavaMod() {
    }

    @Override
    public void loadContent() {
        taladroMultiusos = new Drill("taladro-multiusos-5x5") {{
            localizedName = "Taladro Multiusos Titán 5x5";
            description = "Taladro 5x5 todo-en-uno: extrae ultra rápido, dispara rayos láser a enemigos, proyecta escudo de 15,000 y construye planos cercanos.";
            size = 5;
            health = 15000;
            itemCapacity = 15000;
            tier = 10;
            drillTime = 1f;
            hasPower = false;
            consumesPower = false;
            drawRim = false;
            update = true;

            requirements(Category.production, with(Items.copper, 250));
            researchCost = with(Items.copper, 150);

            buildType = () -> new DrillBuild() {
                public float reloadTimer = 0f;
                public float shieldHealth = 15000f;
                public float maxShield = 15000f;
                public float shieldRadius = 140f;

                @Override
                public void updateTile() {
                    super.updateTile();

                    // 1. Regeneración de escudo de 15,000 de vida
                    if (shieldHealth < maxShield) {
                        shieldHealth = Math.min(maxShield, shieldHealth + 15f * Time.delta);
                    }

                    // 2. Torreta automática (dispara rayos láser cada 10 ticks sin gastar munición)
                    reloadTimer += Time.delta;
                    if (reloadTimer >= 10f) {
                        Teamc target = Units.bestTarget(team, x, y, 420f, e -> !e.dead(), b -> true, UnitSorts.closest);
                        if (target != null) {
                            reloadTimer = 0f;
                            float angle = angleTo(target);
                            Bullets.lancerLaser.create(this, team, x, y, angle, 1f, 1f);
                            Sounds.laser.at(x, y);
                        }
                    }

                    // 3. Ayuda de construcción y reparación automática en rango
                    Vars.indexer.eachBlock(this, 350f, b -> b.damaged() || b instanceof ConstructBlock.ConstructBuild, b -> {
                        if (b.damaged()) {
                            b.heal(10f * Time.delta);
                        }
                        if (b instanceof ConstructBlock.ConstructBuild) {
                            ConstructBlock.ConstructBuild cb = (ConstructBlock.ConstructBuild) b;
                            cb.progress += 0.04f * Time.delta;
                            if (cb.progress >= 1f) {
                                cb.construct(UnitTypes.alpha.create(team), this, 1f, cb.lastConfig);
                            }
                        }
                    });
                }

                @Override
                public void draw() {
                    super.draw();
                    // Dibuja el escudo hexagonal alrededor del taladro
                    if (shieldHealth > 0) {
                        Draw.z(Layer.shields);
                        Draw.color(team.color, Color.white, 0.25f);
                        Lines.stroke(2.5f);
                        Lines.poly(x, y, 6, shieldRadius);
                        Draw.reset();
                    }
                }
            };
        }

            @Override
            public void load() {
                super.load();
                region = Core.atlas.find("blast-drill");
                rotatorRegion = Core.atlas.find("blast-drill-rotator");
                topRegion = Core.atlas.find("blast-drill-top");
            }
        };

        // Se conecta al árbol tecnológico justo debajo del Taladro Mecánico
        if (Blocks.mechanicalDrill.techNode != null) {
            new TechTree.TechNode(Blocks.mechanicalDrill.techNode, taladroMultiusos, taladroMultiusos.researchRequirements());
        }
    }
}
