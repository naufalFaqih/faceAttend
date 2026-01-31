# Model File Required

## MobileFaceNet TFLite Model

Aplikasi FaceAttend membutuhkan file model `mobile_face_net.tflite` untuk face recognition.

### Cara mendapatkan model:

#### Option 1: Download dari Kaggle

1. Kunjungi https://www.kaggle.com/datasets/nicktien/mobilefacenet-tflite
2. Download file `MobileFaceNet.tflite`
3. Rename menjadi `mobile_face_net.tflite`
4. Letakkan di folder `app/src/main/assets/`

#### Option 2: Convert sendiri

1. Download pretrained MobileFaceNet dari https://github.com/sirius-ai/MobileFaceNet_TF
2. Convert model ke TFLite format menggunakan TensorFlow

#### Option 3: Gunakan model alternatif

Anda bisa menggunakan model face recognition lain yang kompatibel:

- FaceNet (facenet.tflite)
- ArcFace MobileNet

### Spesifikasi Model yang Dibutuhkan:

- Input: [1, 112, 112, 3] (RGB image 112x112)
- Output: [1, 192] atau [1, 128] (embedding vector)
- Format: TensorFlow Lite (.tflite)

### Struktur folder setelah menambahkan model:

```
app/src/main/assets/
└── mobile_face_net.tflite
```

### Catatan:

- Pastikan nama file PERSIS `mobile_face_net.tflite`
- Jika menggunakan model dengan ukuran embedding berbeda, update `Constants.kt`:
  ```kotlin
  const val EMBEDDING_SIZE = 192  // atau 128 sesuai model
  ```
