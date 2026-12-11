package dev.kholid.deviceinfo.data.system

import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.opengl.GLES20

data class GlInfo(
    val vendor: String?,
    val renderer: String?,
    val version: String?,
    val shadingLanguageVersion: String?,
    val extensions: List<String>,
)

/**
 * Reads GL strings through a throwaway 1x1 pbuffer EGL context. Every step
 * tears down in `finally` (unbind, destroy surface/context, terminate
 * display) so no context leaks, and any failure maps to null instead of a
 * crash. Call from Dispatchers.IO; must not run on the UI thread.
 */
fun probeGlEs(): GlInfo? = runCatching {
    val display: EGLDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
    if (display === EGL14.EGL_NO_DISPLAY) return null
    val version = IntArray(2)
    if (!EGL14.eglInitialize(display, version, 0, version, 1)) return null
    try {
        probeWithDisplay(display)
    } finally {
        EGL14.eglTerminate(display)
    }
}.getOrNull()

private fun probeWithDisplay(display: EGLDisplay): GlInfo? {
    val configAttribs = intArrayOf(
        EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
        EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
        EGL14.EGL_RED_SIZE, 8,
        EGL14.EGL_GREEN_SIZE, 8,
        EGL14.EGL_BLUE_SIZE, 8,
        EGL14.EGL_NONE,
    )
    val configs = arrayOfNulls<EGLConfig>(1)
    val numConfigs = IntArray(1)
    if (!EGL14.eglChooseConfig(display, configAttribs, 0, configs, 0, configs.size, numConfigs, 0)) {
        return null
    }
    val config = configs[0] ?: return null
    val surfaceAttribs = intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE)
    val surface: EGLSurface = EGL14.eglCreatePbufferSurface(display, config, surfaceAttribs, 0)
    if (surface === EGL14.EGL_NO_SURFACE) return null
    try {
        val context = createContext(display, config) ?: return null
        try {
            if (!EGL14.eglMakeCurrent(display, surface, surface, context)) return null
            try {
                val extensions = GLES20.glGetString(GLES20.GL_EXTENSIONS)
                    ?.split(Regex("\\s+"))
                    ?.filter { it.isNotBlank() }
                    .orEmpty()
                return GlInfo(
                    vendor = GLES20.glGetString(GLES20.GL_VENDOR),
                    renderer = GLES20.glGetString(GLES20.GL_RENDERER),
                    version = GLES20.glGetString(GLES20.GL_VERSION),
                    shadingLanguageVersion = GLES20.glGetString(GLES20.GL_SHADING_LANGUAGE_VERSION),
                    extensions = extensions,
                )
            } finally {
                EGL14.eglMakeCurrent(
                    display,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_CONTEXT,
                )
            }
        } finally {
            EGL14.eglDestroyContext(display, context)
        }
    } finally {
        EGL14.eglDestroySurface(display, surface)
    }
}

private fun createContext(display: EGLDisplay, config: EGLConfig): EGLContext? {
    // Prefer an ES 3 context so the VERSION string reports the real ES level;
    // fall back to ES 2, which every ES-capable device provides.
    for (clientVersion in listOf(3, 2)) {
        val attribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, clientVersion, EGL14.EGL_NONE)
        val context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, attribs, 0)
        if (context !== EGL14.EGL_NO_CONTEXT) return context
    }
    return null
}
