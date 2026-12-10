package com.cheatprogram.render;

import com.cheatprogram.compat.legacy.LegacyRenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.cheatprogram.compat.legacy.*;
import com.cheatprogram.compat.legacy.LegacyCoreShaders;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/** A genuine oriented world plane. Camera rotation is used only to project and pick it. */
public record AppCastPlane(Vec3 center,float width,float height,float yaw,float pitch,float roll,float curvature,boolean verticalCurve,int curveSegments) {
    public AppCastPlane(Vec3 center,float width,float height,float yaw,float pitch,float roll){this(center,width,height,yaw,pitch,roll,0,false,48);}
    private CastSurface surface(){return new CastSurface(width,height,curvature,verticalCurve,curveSegments);}
    public Vec3 normal(double u,double v){var p=surface().normal(u,v);return rotated(p.x(),p.y(),p.z());}
    public record Hit(double u,double v,double distance) { }
    public Quaternionf rotation(){return new Quaternionf().rotateY((float)Math.toRadians(-yaw)).rotateX((float)Math.toRadians(pitch)).rotateZ((float)Math.toRadians(roll));}
    private Vec3 rotated(double x,double y,double z){Vector3f p=rotation().transform(new Vector3f((float)x,(float)y,(float)z));return new Vec3(p);}
    public Vec3 right(){return rotated(1,0,0);}
    public Vec3 up(){return rotated(0,1,0);}
    public Vec3 normal(){return rotated(0,0,1);}
    public Vec3 point(double u,double v){var p=surface().point(u,v);return center.add(rotated(p.x(),p.y(),p.z()));}
    public Hit pick(Vec3 origin,Vec3 ray,boolean bounded){
        Vec3 p=origin.subtract(center),right=right(),up=up(),normal=normal();
        var hit=surface().pick(new CastSurface.Point(p.dot(right),p.dot(up),p.dot(normal)),new CastSurface.Point(ray.dot(right),ray.dot(up),ray.dot(normal)),bounded);
        return hit==null?null:new Hit(hit.u(),hit.v(),hit.distance());
    }
    private void vertex(LegacyBufferBuilder b,Matrix4f pose,CastSurface surface,double u,double v,int color){
        var p=surface.point(u,v);b.addVertex(pose,(float)p.x(),(float)p.y(),(float)p.z()).setUv((float)u,(float)v).setColor(color);
    }
    public void draw(Render3D renderer,ResourceLocation texture,float opacity,boolean throughWalls,boolean frame){
        draw(renderer,texture,opacity,throughWalls,frame,1);
    }
    public void draw(Render3D renderer,ResourceLocation texture,float opacity,boolean throughWalls,boolean frame,float brightness){
        if(renderer.camera.distanceToSqr(center)>512*512)return;
        Matrix4f pose=new Matrix4f().translation((float)(center.x-renderer.camera.x),(float)(center.y-renderer.camera.y),(float)(center.z-renderer.camera.z)).rotate(rotation());
        renderer.begin();
        try{
            if(!throughWalls)LegacyRenderSystem.enableDepthTest();LegacyRenderSystem.setShaderColor(1,1,1,1);
            if(texture!=null){
                LegacyRenderSystem.setShader(LegacyCoreShaders.POSITION_TEX_COLOR);LegacyRenderSystem.setShaderTexture(0,texture);
                LegacyBufferBuilder b=LegacyTesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
                int color=Math.round(Math.max(0,Math.min(1,opacity))*255)<<24|0xffffff;
                float light=Math.max(.1f,Math.min(2,brightness));LegacyRenderSystem.setShaderColor(light,light,light,1);
                CastSurface surface=surface();int strips=surface.segments();
                for(int i=0;i<strips;i++){
                    double from=i/(double)strips,to=(i+1)/(double)strips;
                    double u0=verticalCurve?0:from,u1=verticalCurve?1:to,v0=verticalCurve?from:0,v1=verticalCurve?to:1;
                    vertex(b,pose,surface,u0,v0,color);vertex(b,pose,surface,u0,v1,color);
                    vertex(b,pose,surface,u1,v1,color);vertex(b,pose,surface,u1,v0,color);
                }
                com.cheatprogram.compat.legacy.LegacyRenderSystem.drawWithShader(b.buildOrThrow());
            }
            if(frame||texture==null){
                int color=texture==null?0xffd9a661:0xffc9e4ff;int strips=surface().segments();
                for(int i=0;i<strips;i++){
                    double a=i/(double)strips,b=(i+1)/(double)strips;
                    if(verticalCurve){renderer.line(point(0,a),point(0,b),color,1.5f);renderer.line(point(1,a),point(1,b),color,1.5f);}
                    else{renderer.line(point(a,0),point(b,0),color,1.5f);renderer.line(point(a,1),point(b,1),color,1.5f);}
                }
                if(verticalCurve){renderer.line(point(0,0),point(1,0),color,1.5f);renderer.line(point(0,1),point(1,1),color,1.5f);}
                else{renderer.line(point(0,0),point(0,1),color,1.5f);renderer.line(point(1,0),point(1,1),color,1.5f);}

            }
        }finally{LegacyRenderSystem.setShaderColor(1,1,1,1);renderer.end();}
    }
    private Vec3 toLocal(Vec3 world) {
        Vec3 delta = world.subtract(center);
        return new Vec3(delta.dot(right()), delta.dot(up()), delta.dot(normal()));
    }

    private Vec3 toWorld(Vec3 local) {
        return center.add(rotated(local.x, local.y, local.z));
    }

    /** Surface geometry shared by drawing, picking, dragging and the application cursor. */
    public Vec3 filmPoint(double u, double v) {
        return toWorld(new AppCastGhostGeometry(width, height).film(u, v));
    }

    public double filmU(Vec3 viewer, double u) {
        return AppCastGhostGeometry.rearView(toLocal(viewer)) ? 1 - u : u;
    }

    public Hit pickGhost(Vec3 origin, Vec3 ray, boolean bounded) {
        Vec3 direction = new Vec3(ray.dot(right()), ray.dot(up()), ray.dot(normal()));
        return new AppCastGhostGeometry(width, height).pick(toLocal(origin), direction, bounded);
    }

    public Vec3 defaultFilmProjector() {
        return toWorld(new AppCastGhostGeometry(width, height).defaultProjector());
    }

    public boolean validFilmProjector(Vec3 position) {
        return position != null && new AppCastGhostGeometry(width, height).validProjector(toLocal(position));
    }

    public float filmExposure(Vec3 position) {
        AppCastGhostGeometry optics = new AppCastGhostGeometry(width, height);
        Vec3 local = position == null ? optics.defaultProjector() : toLocal(position);
        return optics.validProjector(local) ? (float) optics.exposure(local, Vec3.ZERO) : 0;
    }

    /** The projected image is displayed directly on the 45-degree rear-projection film. */
    public void drawGhost(Render3D renderer, ResourceLocation texture, float opacity, boolean throughWalls, boolean frame,
                          float brightness, boolean suppressBlack, Vec3 projector, float illumination, boolean showProjector, String quality, com.cheatprogram.capture.ProjectorLightSamples projectorLight) {
        if (renderer.camera.distanceToSqr(center) > 512 * 512) return;
        AppCastGhostGeometry optics = new AppCastGhostGeometry(width, height);
        Vec3 eye = toLocal(renderer.camera);
        Vec3 source = projector == null ? optics.defaultProjector() : toLocal(projector);
        Matrix4f pose = new Matrix4f().translation((float)(center.x - renderer.camera.x),
                (float)(center.y - renderer.camera.y), (float)(center.z - renderer.camera.z)).rotate(rotation());
        Vec3 topLeft = optics.film(0, 0), bottomLeft = optics.film(0, 1);
        Vec3 bottomRight = optics.film(1, 1), topRight = optics.film(1, 0);
        boolean hasLight = illumination > 0 && optics.validProjector(source);
        double viewing = optics.visibility(eye);
        float leftU = AppCastGhostGeometry.rearView(eye) ? 1f : 0f;
        float rightU = 1f - leftU;
        boolean nativeQuality = "film_native".equals(quality);
        boolean classicQuality = "film_classic".equals(quality);
        boolean enhancedQuality = !nativeQuality && !classicQuality;
        renderer.begin();
        try {
            if (!throughWalls) LegacyRenderSystem.enableDepthTest();
            LegacyRenderSystem.setShaderColor(1, 1, 1, 1);
            if (classicQuality) ghostPanel(pose, topLeft, bottomLeft, bottomRight, topRight, 0x0d9cdfff, 0x0673b5db);
            if (hasLight && texture != null && viewing > 0) {
                float light = Math.clamp(brightness, .1f, 2);
                float transmission = opacity * (nativeQuality ? 1 : suppressBlack ? .86f : .72f)
                        * (float) viewing * Math.clamp(illumination, 0, 1);
                var shader = enhancedQuality ? Shaders.get(Shaders.PROJECTION_FILM) : nativeQuality ? Shaders.get(Shaders.PROJECTION_FILM_NATIVE) : null;
                if (shader == null) LegacyRenderSystem.setShader(LegacyCoreShaders.POSITION_TEX_COLOR);
                else LegacyRenderSystem.setShader(shader);
                LegacyRenderSystem.setShaderTexture(0, texture);
                int sampler = enhancedQuality ? FilmTextureSampling.bind() : -1;
                try {
                    LegacyRenderSystem.setShaderColor(light, light, light, 1);
                    if (shader != null) {
                        shader.safeGetUniform("SuppressBlack").set(suppressBlack ? 1f : 0f);
                        LegacyRenderSystem.blendFuncSeparate(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA,
                                GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
                    } else if (suppressBlack) {
                        LegacyRenderSystem.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE);
                    }
                    LegacyBufferBuilder image = LegacyTesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
                    ghostPixel(image, pose, topLeft, leftU, 0, ghostAlpha(transmission * (float) optics.exposure(source, topLeft)));
                    ghostPixel(image, pose, bottomLeft, leftU, 1, ghostAlpha(transmission * (float) optics.exposure(source, bottomLeft)));
                    ghostPixel(image, pose, bottomRight, rightU, 1, ghostAlpha(transmission * (float) optics.exposure(source, bottomRight)));
                    ghostPixel(image, pose, topRight, rightU, 0, ghostAlpha(transmission * (float) optics.exposure(source, topRight)));
                    BufferUploader.drawWithShader(image.buildOrThrow());
                } finally {
                    FilmTextureSampling.restore(sampler);
                }
                LegacyRenderSystem.defaultBlendFunc();
                LegacyRenderSystem.setShaderColor(1, 1, 1, 1);
            }
            if (showProjector && hasLight && texture != null && projectorLight != null && projectorLight.lit()) {
                LegacyRenderSystem.enableDepthTest();
                try {
                    ghostBeam(pose, source, eye, projectorLight, AppCastGhostGeometry.rearView(eye),
                            opacity * Math.clamp(brightness, .1f, 2f) * Math.clamp(illumination, 0, 1));
                } finally {
                    if (throughWalls) LegacyRenderSystem.disableDepthTest();
                }
            }
            if (frame) ghostOutline(renderer, topLeft, bottomLeft, bottomRight, topRight);
            if (showProjector) ghostProjectorPoint(pose, source, eye);
        } finally {
            LegacyRenderSystem.defaultBlendFunc();
            LegacyRenderSystem.setShaderColor(1, 1, 1, 1);
            renderer.end();
        }
    }

    private void ghostBeam(Matrix4f pose, Vec3 source, Vec3 eye,
                           com.cheatprogram.capture.ProjectorLightSamples light, boolean mirrored, float intensity) {
        LegacyRenderSystem.setShader(LegacyCoreShaders.POSITION_COLOR);
        LegacyRenderSystem.blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO, GL11.GL_ONE);
        try {
            LegacyBufferBuilder mesh = LegacyTesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
            ProjectorBeam.emit(light, source, eye, width, height, mirrored, intensity,
                    (x, y, z, color) -> mesh.addVertex(pose, (float)x, (float)y, (float)z).setColor(color));
            var batch = mesh.build();
            if (batch != null) LegacyRenderSystem.drawWithShader(batch);
        } finally {
            LegacyRenderSystem.defaultBlendFunc();
        }
    }

    private static void ghostProjectorPoint(Matrix4f pose,Vec3 point,Vec3 eye){
        Vec3 facing=eye.subtract(point);
        double distance=facing.length();
        if(distance<.05||distance>512)return;
        facing=facing.scale(1/distance);
        Vec3 reference=Math.abs(facing.y)>.98?new Vec3(1,0,0):new Vec3(0,1,0);
        Vec3 horizontal=reference.cross(facing).normalize();
        Vec3 vertical=facing.cross(horizontal);
        double radius=Math.clamp(distance*.014,.041,.55);
        LegacyRenderSystem.setShader(LegacyCoreShaders.POSITION_COLOR);
        LegacyBufferBuilder mesh=LegacyTesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.POSITION_COLOR);
        int segments=18;
        Vec3 previous=horizontal.scale(radius);
        for(int i=1;i<=segments;i++){
            double angle=i*Math.PI*2/segments;
            Vec3 next=horizontal.scale(Math.cos(angle)*radius).add(vertical.scale(Math.sin(angle)*radius));
            ghostColor(mesh,pose,point,0xfffaf7df);
            ghostColor(mesh,pose,point.add(previous.scale(.43)),0xffffdb74);
            ghostColor(mesh,pose,point.add(next.scale(.43)),0xffffdb74);
            ghostColor(mesh,pose,point.add(previous.scale(.43)),0x96ffd574);
            ghostColor(mesh,pose,point.add(previous),0x00ffd574);
            ghostColor(mesh,pose,point.add(next),0x00ffd574);
            ghostColor(mesh,pose,point.add(previous.scale(.43)),0x96ffd574);
            ghostColor(mesh,pose,point.add(next),0x00ffd574);
            ghostColor(mesh,pose,point.add(next.scale(.43)),0x96ffd574);
            previous=next;
        }
        LegacyRenderSystem.drawWithShader(mesh.buildOrThrow());
    }

    private static void ghostColor(LegacyBufferBuilder mesh,Matrix4f pose,Vec3 point,int color){
        mesh.addVertex(pose,(float)point.x,(float)point.y,(float)point.z).setColor(color);
    }
    private static int ghostAlpha(float opacity){
        return Math.round(Math.max(0,Math.min(1,opacity))*255)<<24|0xffffff;
    }
    private static void ghostPixel(LegacyBufferBuilder b,Matrix4f pose,Vec3 p,float u,float v,int color){
        b.addVertex(pose,(float)p.x,(float)p.y,(float)p.z).setUv(u,v).setColor(color);
    }
    private static void ghostPanel(Matrix4f pose, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int top, int bottom) {
        LegacyRenderSystem.setShader(LegacyCoreShaders.POSITION_COLOR);
        LegacyBufferBuilder mesh = LegacyTesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        mesh.addVertex(pose, (float) a.x, (float) a.y, (float) a.z).setColor(top);
        mesh.addVertex(pose, (float) b.x, (float) b.y, (float) b.z).setColor(bottom);
        mesh.addVertex(pose, (float) c.x, (float) c.y, (float) c.z).setColor(bottom);
        mesh.addVertex(pose, (float) d.x, (float) d.y, (float) d.z).setColor(top);
        BufferUploader.drawWithShader(mesh.buildOrThrow());
    }

    private void ghostOutline(Render3D renderer,Vec3 a,Vec3 b,Vec3 c,Vec3 d){
        Vec3 aw=center.add(rotated(a.x,a.y,a.z)),bw=center.add(rotated(b.x,b.y,b.z));
        Vec3 cw=center.add(rotated(c.x,c.y,c.z)),dw=center.add(rotated(d.x,d.y,d.z));
        int color = 0xd2cdeeff;
        renderer.line(aw,bw,color,1f);
        renderer.line(bw,cw,color,1f);
        renderer.line(cw,dw,color,1f);
        renderer.line(dw,aw,color,1f);
    }
    /** The application pointer belongs to the plane, not to the player's HUD. */
    public void cursor(Render3D renderer,double u,double v){
        double size=Math.min(width,height)*.025;
        Vec3 offset=normal(u,v).scale(.004),tip=point(u,v).add(offset);
        Vec3 a=point(u+size*.55/width,v+size/height).add(offset),b=point(u+size*.18/width,v+size*.78/height).add(offset);
        renderer.begin();try{renderer.line(tip,a,0xcc000000,4);renderer.line(a,b,0xcc000000,4);renderer.line(b,tip,0xcc000000,4);renderer.line(tip,a,0xffffffff,2);renderer.line(a,b,0xffffffff,2);renderer.line(b,tip,0xffffffff,2);}finally{renderer.end();}
    }
}
