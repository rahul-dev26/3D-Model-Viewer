# 3D Model Viewer

An interactive Android application built using Kotlin and Google Filament that allows users to load, display and interact with multiple 3D models simultaneously.

Each model can be independently moved, resized, rotated and zoomed within a single workspace.

![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Minimum SDK](https://img.shields.io/badge/Min%20SDK-24-blue?style=flat-square)
![Target SDK](https://img.shields.io/badge/Target%20SDK-35-green?style=flat-square)
![Filament](https://img.shields.io/badge/Google-Filament-orange?style=flat-square)

## Download APK

[![Download APK](https://img.shields.io/badge/Download-Signed%20APK-2563EB?style=for-the-badge&logo=android&logoColor=white)](https://github.com/rahul-dev26/3D-Model-Viewer/raw/refs/heads/main/apk/3D-Model-Viewer.apk)

## Screenshots

| Home Screen | Model Selection | Part Labels | Multiple Models |
|:---:|:---:|:---:|:---:|
| <img src="image/image_1.png" width="200" alt="Home Screen"/> | <img src="image/image_2.png" width="200" alt="Model Selection"/> | <img src="image/image_3.png" width="200" alt="Part Labels"/> | <img src="image/image_4.png" width="200" alt="Multiple Models"/> |

## Features

- Single Activity architecture
- Multiple 3D models on a single canvas
- Independent model interaction
- Draggable model containers
- Pinch-to-resize functionality
- 3D model rotation and zoom
- Dynamic part labels with connector lines
- Offline model loading
- Automatic resource cleanup
- Dark theme interface

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Kotlin | Application development |
| XML | User interface |
| ViewBinding | View management |
| Google Filament | 3D rendering |
| gltfio | GLB model loading |
| TextureView | Rendering surface |
| Kotlin Coroutines | Asynchronous operations |
| HandlerThread | Dedicated rendering thread |
| RecyclerView | Model selection |
| Canvas | Label rendering |
| ScaleGestureDetector | Pinch gestures |

## Available Models

| Model | Category | Part Labels |
|-------|----------|-------------|
| Bulb | Physics | 6 |
| Lungs | Human Anatomy | 5 |
| Microscope | Scientific Instrument | 12 |
| Solar System | Astronomy | 9 |
| Fiagena | Microbiology | 7 |
| **Total** | **5 Models** | **39 Labels** |

All five GLB models are bundled with the application and can be accessed without an internet connection.

## How to Use

1. Launch the application.
2. Tap the **Add Model** button.
3. Select a model from the available list.
4. Drag the model container to reposition it.
5. Pinch to resize the container.
6. Enable **Orbit** mode to rotate and zoom the model.
7. Tap **Tags** to display or hide part labels.
8. Tap the close button to remove the model.

## Gesture Controls

The application supports two independent interaction modes.

| Gesture | Move Mode | Orbit Mode |
|---------|-----------|------------|
| One-finger drag | Move container | Rotate model |
| Two-finger pinch | Resize container | Zoom model |

Each model maintains its own interaction state, allowing users to interact with one model without affecting the others.

### Model Controls

| Button | Functionality |
|--------|---------------|
| Move | Enables container movement and resizing |
| Orbit | Enables model rotation and zoom |
| Tags | Shows or hides part labels |
| Close | Removes the model and releases its resources |

## Why Google Filament?

I chose Google Filament because it provides hardware-accelerated 3D rendering and built-in support for glTF and GLB models through gltfio.

Filament provides direct access to model transformations, camera projection and rendering resources. These capabilities make it suitable for implementing dynamic part labels and managing multiple models within a single Activity.

Sharing the rendering engine across multiple model containers also helps reduce resource duplication.

## Project Structure

```text
3D-Model-Viewer
│
├── app/
│   └── src/main/
│       │
│       ├── assets/models/
│       │   ├── Bulb.glb
│       │   ├── Lungs.glb
│       │   ├── Microscope.glb
│       │   ├── solarsystem.glb
│       │   └── Fiagena.glb
│       │
│       ├── java/dev/rahul/viewer/
│       │   │
│       │   ├── MainActivity.kt
│       │   │
│       │   ├── adapter/
│       │   │   └── ModelAdapter.kt
│       │   │
│       │   ├── model/
│       │   │   └── ModelItem.kt
│       │   │
│       │   ├── gesture/
│       │   │   └── ModelGestureListener.kt
│       │   │
│       │   ├── view/
│       │   │   ├── ModelContainerView.kt
│       │   │   └── LabelOverlayView.kt
│       │   │
│       │   └── renderer/
│       │       ├── FilamentHost.kt
│       │       ├── ModelRenderer.kt
│       │       └── LabelProjector.kt
│       │
│       └── res/layout/
│           ├── activity_main.xml
│           ├── dialog_model_selection.xml
│           ├── item_model.xml
│           └── layout_model_container.xml
│
├── apk/
│   └── 3D-Model-Viewer.apk
│
├── image/
│   ├── image_1.png
│   ├── image_2.png
│   ├── image_3.png
│   └── image_4.png
│
└── README.md
```

## Application Architecture

The application separates UI management, gesture handling, rendering and label projection into individual classes.

| Component | Responsibility |
|-----------|----------------|
| MainActivity | Manages the workspace and model lifecycle |
| ModelAdapter | Displays available models |
| ModelItem | Stores model information and interaction state |
| ModelContainerView | Manages individual model containers |
| ModelGestureListener | Handles drag and pinch gestures |
| FilamentHost | Manages shared rendering resources |
| ModelRenderer | Loads and renders 3D models |
| LabelProjector | Converts 3D world coordinates into screen coordinates |
| LabelOverlayView | Draws labels and connector lines |

## Dynamic Part Labels

The application reads label information from the `extras.prop` field of GLB model nodes.

### Implementation

1. Extract label text from node metadata.
2. Retrieve the world transformation of each labelled node.
3. Calculate the node's world position.
4. Project 3D coordinates into 2D screen coordinates using the camera projection and view matrices.
5. Draw labels and connector lines using Android Canvas.
6. Update label positions on every rendered frame during rotation and zoom.

Labels are hidden by default and can be enabled independently for each model.

## Performance Optimizations

Performance on low-end Android devices was a primary consideration during development.

### Shared Rendering Engine

A single Filament engine, renderer, camera and lighting setup are shared across model containers to reduce rendering overhead and resource duplication.

### On-Demand Rendering

Models are rendered when required during loading, rotation, zoom or label updates.

Continuous rendering is avoided when models are idle, reducing unnecessary GPU operations and battery consumption.

### Background Processing

Model loading and rendering operations are handled on a dedicated rendering thread to keep the main UI thread responsive.

### Memory Management

- Memory-mapped GLB file loading.
- Fixed rendering resolution of 448 × 448 pixels.
- Pending rendering requests are combined.
- Existing rendered content is reused during container movement and resizing.
- Model metadata is extracted once during loading.

### Gesture Optimization

Container movement and resizing are handled through Android View transformations.

A new 3D frame is requested when the model's rotation, zoom or label state changes.

### Resource Cleanup

When a model is removed, the following resources are released.

- Filament asset
- Scene
- Swap chain
- Rendering surface
- Pending rendering callbacks

Shared rendering resources are released when the Activity is destroyed.

## Trade-offs

| Decision | Benefit | Trade-off |
|----------|---------|-----------|
| Fixed rendering resolution | Reduced GPU workload | Reduced sharpness when enlarged |
| Shared rendering engine | Lower resource duplication | Rendering operations are serialized |
| On-demand rendering | Reduced idle GPU usage | Continuous animations require additional rendering logic |
| Original model textures | Preserves texture detail | Higher memory consumption |
| Independent model instances | Independent interaction | Additional memory for duplicate models |

## Testing

| Test | Status |
|------|--------|
| Release Build | Passed |
| APK Signature Verification | Passed |
| GLB Asset Validation | Passed |
| Model State Unit Tests | Passed |
| Rotation Calculation Tests | Passed |
| Zoom Boundary Tests | Passed |
| Low-end Device Performance Profiling | Pending |

### Performance Target

- Five models loaded simultaneously.
- Target frame rate of 30 FPS or higher during interaction.
- Target devices with 2–3 GB RAM.
- Reduced unnecessary CPU and GPU usage.

Actual frame rate and memory measurements on a low-end physical device are pending.

## Known Limitations

- Labels may overlap when multiple parts are close together.
- Large textures may consume additional GPU memory.
- Model containers can overlap when repositioned.
- Workspace state is not persisted after process recreation.
- Loading complex models may temporarily delay other rendering operations.
- Embedded model animations are currently unsupported.

## Future Improvements

- Adaptive rendering resolution based on device capabilities.
- Improved label collision detection.
- Model caching and texture optimization.
- Save and restore workspace state.
- Support for additional GLB models.
- Support for model animations.
- Improved memory management for duplicate model instances.

## Requirements

| Requirement | Version |
|-------------|---------|
| Android Studio | Compatible with Android Gradle Plugin 8.7.3 |
| JDK | 17 |
| Minimum SDK | 24 (Android 7.0) |
| Target SDK | 35 |
| Compile SDK | 35 |
| OpenGL ES | 3.0 or higher |
| Gradle | 8.9 |
| Google Filament | 1.56.0 |

## Installation

### Clone the Repository

```bash
git clone https://github.com/rahul-dev26/3D-Model-Viewer.git
```

### Navigate to the Project

```bash
cd 3D-Model-Viewer
```

### Build and Run

1. Open the project in Android Studio.
2. Configure JDK 17.
3. Allow Gradle synchronization to complete.
4. Connect an Android device with USB debugging enabled.
5. Build and run the application.

### Build Using Terminal

```bash
./gradlew assembleDebug
```

### Run Unit Tests

```bash
./gradlew testDebugUnitTest
```

### Install APK Using ADB

```bash
adb install -r apk/3D-Model-Viewer.apk
```

## APK Installation

1. Download the signed APK using the download button above.
2. Open the downloaded APK on an Android device.
3. Allow installation from the selected source if prompted.
4. Install and launch the application.

## Acknowledgements

- [Google Filament](https://github.com/google/filament)
- [Android Developers](https://developer.android.com/)
- [Kotlin](https://kotlinlang.org/)

The five GLB models were provided as part of the technical screening assignment by Infusory Future Tech Labs Pvt. Ltd.

---

## Developer

**Rahul Kumar**  
Android Developer

- GitHub: [rahul-dev26](https://github.com/rahul-dev26)
- Portfolio: [rahulandroid.in](https://rahulandroid.in)

---

Built with Kotlin and Google Filament.