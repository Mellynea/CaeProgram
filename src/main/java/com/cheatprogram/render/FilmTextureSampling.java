package com.cheatprogram.render;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.EXTTextureFilterAnisotropic;

/** Smooths the tilted film without changing the capture texture or another renderer's sampler. */
public final class FilmTextureSampling {
    private static int sampler;

    private FilmTextureSampling() { }

    public static int bind() {
        var capabilities = GL.getCapabilities();
        if (!capabilities.OpenGL33 && !capabilities.GL_ARB_sampler_objects) return -1;
        if (sampler == 0) {
            sampler = GL33.glGenSamplers();
            GL33.glSamplerParameteri(sampler, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL33.glSamplerParameteri(sampler, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL33.glSamplerParameteri(sampler, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GL33.glSamplerParameteri(sampler, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            if (capabilities.GL_EXT_texture_filter_anisotropic) {
                float maximum = GL11.glGetFloat(EXTTextureFilterAnisotropic.GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT);
                GL33.glSamplerParameterf(sampler, EXTTextureFilterAnisotropic.GL_TEXTURE_MAX_ANISOTROPY_EXT,
                        Math.min(4, maximum));
            }
        }
        int previous = GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING, 0);
        GL33.glBindSampler(0, sampler);
        return previous;
    }

    public static void restore(int previous) {
        if (previous >= 0) GL33.glBindSampler(0, previous);
    }

    public static void release() {
        if (sampler == 0) return;
        GL33.glDeleteSamplers(sampler);
        sampler = 0;
    }
}
