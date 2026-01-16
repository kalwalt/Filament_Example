package com.example.filamentexample

import android.os.Bundle
import android.view.Choreographer
import android.view.SurfaceView
import androidx.activity.ComponentActivity
import com.google.android.filament.utils.Manipulator
import com.google.android.filament.utils.ModelViewer
import com.google.android.filament.utils.Utils
import com.google.android.filament.utils.GestureDetector

import com.google.android.filament.Renderer
import com.google.android.filament.EntityManager
import com.google.android.filament.LightManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.filamentexample.ui.theme.FilamentExampleTheme



class MainActivity : ComponentActivity() {

    // 1. Declare the ModelViewer property
    private lateinit var surfaceView: SurfaceView
    private lateinit var modelViewer: ModelViewer
    private val choreographer = Choreographer.getInstance()
    private var cameraManipulator: Manipulator? = null

    private lateinit var gestureDetector: GestureDetector

    // This callback handles the rendering loop
    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            choreographer.postFrameCallback(this)

            // 1. Update your manipulator
            cameraManipulator?.update(1.0f / 60.0f)

            // 2. Sync the manipulator's lookAt with the Filament camera
            cameraManipulator?.let { m ->
                val eye = FloatArray(3)
                val target = FloatArray(3)
                val upward = FloatArray(3)
                m.getLookAt(eye, target, upward)
                modelViewer.camera.lookAt(
                    eye[0].toDouble(), eye[1].toDouble(), eye[2].toDouble(),
                    target[0].toDouble(), target[1].toDouble(), target[2].toDouble(),
                    upward[0].toDouble(), upward[1].toDouble(), upward[2].toDouble()
                )


                // Ensure the projection matches the window aspect ratio
                //val aspect = surfaceView.width.toDouble() / surfaceView.height.toDouble()
                val height = if (surfaceView.height > 0) surfaceView.height else 1
                val aspect = surfaceView.width.toDouble() / height.toDouble()
                modelViewer.camera.setLensProjection(28.0, aspect, 0.1, 100.0)
            }

            modelViewer.render(frameTimeNanos)
        }
    }

    private fun setupScene() {
        // Load a GLB model from the assets folder
        // Replace "model.glb" with your actual file name later!
        loadGlb("models/Duck.glb")

        // VERY IMPORTANT: Add an Indirect Light so we can see the model
        // Filament models look black without an IBL (Image Based Light)
        /*modelViewer.scene.indirectLight = com.google.android.filament.utils.KTX1Loader.createIndirectLight(
            modelViewer.engine,
            readAsset("envs/venice_sunset_1k_ibl.ktx")
        )*/

        // Add this inside setupScene() if you don't have IBL files yet:
        val light = com.google.android.filament.EntityManager.get().create()
        com.google.android.filament.LightManager.Builder(com.google.android.filament.LightManager.Type.DIRECTIONAL)
            .color(1.0f, 1.0f, 1.0f)
            .intensity(100000.0f)
            .direction(0.0f, -1.0f, 0.0f)
            .build(modelViewer.engine, light)
        modelViewer.scene.addEntity(light)

        modelViewer.scene.indirectLight?.intensity = 30000.0f
    }

    private fun loadGlb(name: String) {
        val buffer = readAsset(name)
        modelViewer.loadModelGlb(buffer)
        modelViewer.transformToUnitCube() // Centers and scales the model automatically
    }

    private fun readAsset(assetName: String): java.nio.Buffer {
        val input = assets.open(assetName)
        val bytes = input.readBytes()
        val buffer = java.nio.ByteBuffer.allocateDirect(bytes.size)
        buffer.order(java.nio.ByteOrder.nativeOrder())
        buffer.put(bytes)
        buffer.flip()
        return buffer
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inizializzazione obbligatoria delle librerie native
        Utils.init()

        surfaceView = SurfaceView(this)
        setContentView(surfaceView)

        // Setup del ModelViewer (helper di Filament per caricare GLB velocemente)
        modelViewer = ModelViewer(surfaceView)

        // Configura il colore di background (es. nero per la VR)

        // Instead of modelViewer.view.clearColor = ...
        modelViewer.renderer.setClearOptions(
            com.google.android.filament.Renderer.ClearOptions().apply {
                clearColor = floatArrayOf(0.0f, 0.0f, 0.0f, 1.0f)
                clear = true
            }
        )

        setupScene()

        // Allow the user to rotate/zoom the model
        cameraManipulator = Manipulator.Builder()
            .targetPosition(0.0f, 0.0f, 0.0f)
            .viewport(surfaceView.width, surfaceView.height)
            .build(Manipulator.Mode.ORBIT)


        surfaceView.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            cameraManipulator?.setViewport(surfaceView.width, surfaceView.height)
        }

        // 2. Initialize the GestureDetector with the view and your manipulator
        gestureDetector = GestureDetector(surfaceView, cameraManipulator!!)

        // 3. Pass the event to the gestureDetector instead of the manipulator
        surfaceView.setOnTouchListener { view, event ->
            view.requestFocus()
            gestureDetector.onTouchEvent(event)
            true
        }
    }

    override fun onResume() {
        super.onResume()
        // This starts the rendering loop
        choreographer.postFrameCallback(frameCallback)
    }

    override fun onPause() {
        super.onPause()
        // This stops the rendering loop to save battery/GPU when the app is in the background
        choreographer.removeFrameCallback(frameCallback)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cleanup to prevent memory leaks
        choreographer.removeFrameCallback(frameCallback)
    }

}