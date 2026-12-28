package com.agropesca.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class JacareModel extends EntityModel<JacareRenderState> {
    private final ModelPart corpo, cabeca, mandibula, chapeu, banjo;
    private final ModelPart bracoEsq, bracoDir, pernaEsq, pernaDir;
    private final ModelPart cauda, pontaCauda;

    public JacareModel(ModelPart root) {
        super(root);
        this.corpo = root.getChild("corpo");
        this.cabeca = corpo.getChild("cabeca");
        this.mandibula = cabeca.getChild("mandibula");
        this.chapeu = cabeca.getChild("chapeu");
        this.banjo = corpo.getChild("banjo");
        this.bracoEsq = corpo.getChild("braco_esq");
        this.bracoDir = corpo.getChild("braco_dir");
        this.pernaEsq = root.getChild("perna_esq");
        this.pernaDir = root.getChild("perna_dir");
        this.cauda = root.getChild("cauda");
        this.pontaCauda = cauda.getChild("ponta");
    }

    public static LayerDefinition criarModelo() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition corpo = root.addOrReplaceChild("corpo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-5, -3, -18, 10, 6, 18)
                .texOffs(64, 0).addBox(-4, 2.3F, -17.5F, 8, 1, 17)
                .texOffs(64, 96).addBox(-3, -4, -17, 1, 1, 16)
                .texOffs(64, 96).addBox(2, -4, -17, 1, 1, 16),
                PartPose.offset(0, 17, 6));

        PartDefinition cabeca = corpo.addOrReplaceChild("cabeca", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -4, -6, 8, 5, 6)
                .texOffs(0, 0).addBox(-3, -2, -16, 6, 2, 10)
                .texOffs(64, 64).addBox(-4.5F, -3.5F, -5, 9, 2, 2)
                .texOffs(0, 96).addBox(-4.6F, -3, -4.5F, 9.2F, 1, 1)
                .texOffs(0, 64).addBox(-2.8F, -0.3F, -15.8F, 5.6F, 0.8F, 9.6F),
                PartPose.offset(0, -1, -18));

        cabeca.addOrReplaceChild("mandibula", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3, 0, -10, 6, 1, 10),
                PartPose.offset(0, 0.3F, -6));

        cabeca.addOrReplaceChild("chapeu", CubeListBuilder.create()
                .texOffs(0, 32).addBox(-6, -1, -6, 12, 1, 12)
                .texOffs(0, 32).addBox(-3.5F, -5, -3.5F, 7, 4, 7)
                .texOffs(64, 32).addBox(-3.7F, -2, -3.7F, 7.4F, 1, 7.4F),
                PartPose.offset(0, -4, -3));

        corpo.addOrReplaceChild("banjo", CubeListBuilder.create()
                .texOffs(64, 32).addBox(-4, -1, -4, 8, 2, 8)
                .texOffs(0, 64).addBox(-3, 0.5F, -3, 6, 1, 6)
                .texOffs(64, 32).addBox(4, -0.5F, -1, 13, 1, 2)
                .texOffs(0, 96).addBox(17, -1, -1.5F, 4, 2, 3),
                PartPose.offset(-1, 5, -8));

        CubeListBuilder pata = CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, 0, -1.5F, 3, 6, 3);
        corpo.addOrReplaceChild("braco_esq", pata, PartPose.offset(5, 1, -15));
        corpo.addOrReplaceChild("braco_dir", pata, PartPose.offset(-5, 1, -15));
        root.addOrReplaceChild("perna_esq", pata, PartPose.offset(5, 18, 3));
        root.addOrReplaceChild("perna_dir", pata, PartPose.offset(-5, 18, 3));

        PartDefinition cauda = root.addOrReplaceChild("cauda", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3, -2, 0, 6, 4, 14),
                PartPose.offset(0, 17, 5));
        cauda.addOrReplaceChild("ponta", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-2, -1.5F, 0, 4, 3, 10),
                PartPose.offset(0, 0, 13));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(JacareRenderState state) {
        super.setupAnim(state);
        this.chapeu.visible = state.bebado;
        this.banjo.visible = state.bebado;

        float t = state.ageInTicks;
        float olharX = state.xRot * Mth.DEG_TO_RAD;
        float olharY = state.yRot * Mth.DEG_TO_RAD;

        if (state.bebado) {
            // Em pé, balançando e tocando
            this.corpo.xRot = -Mth.HALF_PI;
            this.corpo.zRot = Mth.sin(t * 0.26F) * 0.08F;
            this.corpo.z = 0;

            this.cabeca.xRot = Mth.HALF_PI + olharX + Mth.sin(t * 0.52F) * 0.08F;
            this.cabeca.zRot = olharY;
            this.mandibula.xRot = 0.15F + Math.abs(Mth.sin(t * 0.26F)) * 0.25F;

            this.pernaEsq.x = 3;
            this.pernaDir.x = -3;
            this.pernaEsq.z = 0;
            this.pernaDir.z = 0;

            this.cauda.z = 1;
            this.cauda.xRot = -0.35F;
            this.pontaCauda.xRot = 0.35F;

            this.banjo.yRot = 0.4F;
            this.bracoEsq.zRot = -0.3F;
            this.bracoEsq.xRot = Mth.sin(t * 0.26F) * 0.12F;
            this.bracoDir.zRot = -0.5F;
            this.bracoDir.xRot = 0.6F + Mth.sin(t * 1.05F) * 0.3F;
        } else {
            // Jacaré normal, de quatro
            this.cabeca.xRot = olharX * 0.4F;
            this.cabeca.yRot = olharY * 0.5F;

            float passo = state.walkAnimationPos * 0.7F;
            float forca = Math.min(state.walkAnimationSpeed, 1.0F);
            float balanco = Mth.cos(passo) * forca;
            this.bracoEsq.xRot = balanco;
            this.pernaDir.xRot = balanco;
            this.bracoDir.xRot = -balanco;
            this.pernaEsq.xRot = -balanco;
            this.cauda.yRot = Mth.sin(t * 0.08F) * 0.15F;
            this.pontaCauda.yRot = Mth.sin(t * 0.08F - 0.8F) * 0.25F;
        }
    }
}
