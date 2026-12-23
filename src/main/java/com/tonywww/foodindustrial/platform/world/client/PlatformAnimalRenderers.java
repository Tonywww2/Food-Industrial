package com.tonywww.foodindustrial.platform.world.client;

import com.tonywww.foodindustrial.platform.PlatformIdentifier;
import com.tonywww.foodindustrial.platform.world.PlatformAnimals;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
//? if >=26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.AdultAndBabyModelPair;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.client.renderer.entity.state.FelineRenderState;
import net.minecraft.client.renderer.entity.state.FoxRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.feline.Ocelot;
import net.minecraft.world.entity.animal.fox.Fox;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
*///?}
//? if >=26.4 {
/*import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
*///?}
//? if neoforge && <26.1 {
/*import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Ocelot;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
*///?}
//? if forge {
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
//?}

/**
 * Custom renderers and model-layer registration for the mod's animals (civet, beaver, duck).
 * Every animal uses its own adult + baby {@link PlatformAnimalModels} geometry and dedicated
 * {@code textures/entity/<id>.png} / {@code <id>_baby.png} Box-UV textures on every node. The client half of
 * {@link PlatformAnimals}; bound by the mod entrypoint on the physical client.
 */
public final class PlatformAnimalRenderers {
    private PlatformAnimalRenderers() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void bind(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
            event.registerLayerDefinition(PlatformAnimalModels.CIVET, PlatformAnimalModels::civetLayer);
            event.registerLayerDefinition(PlatformAnimalModels.CIVET_BABY, PlatformAnimalModels::civetBabyLayer);
            event.registerLayerDefinition(PlatformAnimalModels.BEAVER, PlatformAnimalModels::beaverLayer);
            event.registerLayerDefinition(PlatformAnimalModels.BEAVER_BABY, PlatformAnimalModels::beaverBabyLayer);
            event.registerLayerDefinition(PlatformAnimalModels.DUCK, PlatformAnimalModels::duckLayer);
            event.registerLayerDefinition(PlatformAnimalModels.DUCK_BABY, PlatformAnimalModels::duckBabyLayer);
        });

        //? if >=26.4 {
        /*modBus.addListener((RegisterEvent event) -> event.register(ClientRegistries.ENTITY_RENDERER, registry -> {
            for (PlatformAnimals.Registered animal : PlatformAnimals.animals()) {
                registry.register(BuiltInRegistries.ENTITY_TYPE.getKey(animal.type().get()), renderer(animal));
            }
        }));
        *///?} else {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            for (PlatformAnimals.Registered animal : PlatformAnimals.animals()) {
                String id = animal.id();
                if (animal.body() == PlatformAnimals.Body.OCELOT) {
                    event.registerEntityRenderer((EntityType<Ocelot>) animal.type().get(), ctx -> new CivetRenderer(ctx, id));
                } else if (animal.body() == PlatformAnimals.Body.CHICKEN) {
                    event.registerEntityRenderer((EntityType<Chicken>) animal.type().get(), ctx -> new DuckRenderer(ctx, id));
                } else {
                    event.registerEntityRenderer((EntityType<Fox>) animal.type().get(), ctx -> new BeaverRenderer(ctx, id));
                }
            }
        });
        //?}
    }

    //? if >=26.4 {
    /*private static EntityRendererProvider<?> renderer(PlatformAnimals.Registered animal) {
        String id = animal.id();
        EntityRendererProvider<Ocelot> civet = ctx -> new CivetRenderer(ctx, id);
        EntityRendererProvider<Chicken> duck = ctx -> new DuckRenderer(ctx, id);
        EntityRendererProvider<Fox> beaver = ctx -> new BeaverRenderer(ctx, id);
        return switch (animal.body()) {
            case OCELOT -> civet;
            case CHICKEN -> duck;
            default -> beaver;
        };
    }
    *///?}

    //? if >=26.1 {
    /*private abstract static class DualModelMobRenderer<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>>
        extends MobRenderer<T, S, M> {
        private final AdultAndBabyModelPair<M> models;
        private final Identifier adultTexture;
        private final Identifier babyTexture;

        DualModelMobRenderer(EntityRendererProvider.Context ctx, M adultModel, M babyModel, float shadowRadius, String id) {
            super(ctx, adultModel, shadowRadius);
            this.models = new AdultAndBabyModelPair<>(adultModel, babyModel);
            this.adultTexture = PlatformIdentifier.id("textures/entity/" + id + ".png");
            this.babyTexture = PlatformIdentifier.id("textures/entity/" + id + "_baby.png");
        }

        @Override
        public void submit(S state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
            this.model = this.models.getModel(state.isBaby);
            super.submit(state, poseStack, collector, cameraState);
        }

        @Override
        public Identifier getTextureLocation(S state) {
            return state.isBaby ? this.babyTexture : this.adultTexture;
        }
    }

    private static final class CivetRenderer extends DualModelMobRenderer<Ocelot, FelineRenderState, PlatformAnimalModels.CivetModel> {
        CivetRenderer(EntityRendererProvider.Context ctx, String id) {
            super(ctx,
                new PlatformAnimalModels.CivetModel(ctx.bakeLayer(PlatformAnimalModels.CIVET), false),
                new PlatformAnimalModels.CivetModel(ctx.bakeLayer(PlatformAnimalModels.CIVET_BABY), true),
                0.4F, id);
        }

        @Override
        public FelineRenderState createRenderState() {
            return new FelineRenderState();
        }

        @Override
        public void extractRenderState(Ocelot entity, FelineRenderState state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            state.isCrouching = entity.isCrouching();
            state.isSprinting = entity.isSprinting();
        }
    }

    private static final class BeaverRenderer extends DualModelMobRenderer<Fox, FoxRenderState, PlatformAnimalModels.BeaverModel> {
        BeaverRenderer(EntityRendererProvider.Context ctx, String id) {
            super(ctx,
                new PlatformAnimalModels.BeaverModel(ctx.bakeLayer(PlatformAnimalModels.BEAVER), false),
                new PlatformAnimalModels.BeaverModel(ctx.bakeLayer(PlatformAnimalModels.BEAVER_BABY), true),
                0.45F, id);
        }

        @Override
        public FoxRenderState createRenderState() {
            return new FoxRenderState();
        }

        @Override
        public void extractRenderState(Fox entity, FoxRenderState state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            state.isSleeping = entity.isSleeping();
            state.isSitting = entity.isSitting();
            state.isCrouching = entity.isCrouching();
            state.headRollAngle = entity.getHeadRollAngle(partialTick);
        }
    }

    private static final class DuckRenderer extends DualModelMobRenderer<Chicken, ChickenRenderState, PlatformAnimalModels.DuckModel> {
        DuckRenderer(EntityRendererProvider.Context ctx, String id) {
            super(ctx,
                new PlatformAnimalModels.DuckModel(ctx.bakeLayer(PlatformAnimalModels.DUCK)),
                new PlatformAnimalModels.DuckModel(ctx.bakeLayer(PlatformAnimalModels.DUCK_BABY)),
                0.3F, id);
        }

        @Override
        public ChickenRenderState createRenderState() {
            return new ChickenRenderState();
        }

        @Override
        public void extractRenderState(Chicken entity, ChickenRenderState state, float partialTick) {
            super.extractRenderState(entity, state, partialTick);
            state.flap = Mth.lerp(partialTick, entity.oFlap, entity.flap);
            state.flapSpeed = Mth.lerp(partialTick, entity.oFlapSpeed, entity.flapSpeed);
        }
    }
    *///?} else {
    private abstract static class DualModelMobRenderer<T extends Mob, M extends HierarchicalModel<T>> extends MobRenderer<T, M> {
        private final M adultModel;
        private final M babyModel;
        private final ResourceLocation adultTexture;
        private final ResourceLocation babyTexture;

        DualModelMobRenderer(EntityRendererProvider.Context ctx, M adultModel, M babyModel, float shadowRadius, String id) {
            super(ctx, adultModel, shadowRadius);
            this.adultModel = adultModel;
            this.babyModel = babyModel;
            this.adultTexture = PlatformIdentifier.id("textures/entity/" + id + ".png");
            this.babyTexture = PlatformIdentifier.id("textures/entity/" + id + "_baby.png");
        }

        @Override
        public void render(T entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
            this.model = entity.isBaby() ? this.babyModel : this.adultModel;
            super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return entity.isBaby() ? this.babyTexture : this.adultTexture;
        }
    }

    private static final class CivetRenderer extends DualModelMobRenderer<Ocelot, PlatformAnimalModels.CivetModel> {
        CivetRenderer(EntityRendererProvider.Context ctx, String id) {
            super(ctx,
                new PlatformAnimalModels.CivetModel(ctx.bakeLayer(PlatformAnimalModels.CIVET), false),
                new PlatformAnimalModels.CivetModel(ctx.bakeLayer(PlatformAnimalModels.CIVET_BABY), true),
                0.4F, id);
        }
    }

    private static final class BeaverRenderer extends DualModelMobRenderer<Fox, PlatformAnimalModels.BeaverModel> {
        BeaverRenderer(EntityRendererProvider.Context ctx, String id) {
            super(ctx,
                new PlatformAnimalModels.BeaverModel(ctx.bakeLayer(PlatformAnimalModels.BEAVER), false),
                new PlatformAnimalModels.BeaverModel(ctx.bakeLayer(PlatformAnimalModels.BEAVER_BABY), true),
                0.45F, id);
        }
    }

    private static final class DuckRenderer extends DualModelMobRenderer<Chicken, PlatformAnimalModels.DuckModel> {
        DuckRenderer(EntityRendererProvider.Context ctx, String id) {
            super(ctx,
                new PlatformAnimalModels.DuckModel(ctx.bakeLayer(PlatformAnimalModels.DUCK)),
                new PlatformAnimalModels.DuckModel(ctx.bakeLayer(PlatformAnimalModels.DUCK_BABY)),
                0.3F, id);
        }

        @Override
        protected float getBob(Chicken entity, float partialTick) {
            float flap = Mth.lerp(partialTick, entity.oFlap, entity.flap);
            float speed = Mth.lerp(partialTick, entity.oFlapSpeed, entity.flapSpeed);
            return (Mth.sin(flap) + 1.0F) * speed;
        }
    }
    //?}
}
