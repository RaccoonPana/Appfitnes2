package com.example.appfitnes.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

// --- ESTRUCTURA DE DATOS PARA LOS EJERCICIOS DE LA API DE WGER ---
// Estas clases definen cómo se ve un "Ejercicio" y todos sus componentes, 
// tal como los recibimos de la API. Las hemos hecho "Parcelable" para poder
// pasarlas entre pantallas (de la lista al detalle).

@Parcelize
data class CategoryInfo(
    val id: Int,
    val name: String
) : Parcelable

@Parcelize
data class MuscleInfo(
    val id: Int,
    val name: String
) : Parcelable

@Parcelize
data class EquipmentInfo(
    val id: Int,
    val name: String
) : Parcelable

// Esta clase representa las traducciones de un ejercicio a diferentes idiomas.
@Parcelize
data class Translation(
    val id: Int,
    val language: Int,
    // Hacemos el nombre y la descripción opcionales (con ?) porque la API a veces
    // puede no enviarlos para alguna traducción en particular. Esto evita que la app falle.
    val name: String?,
    val description: String?
) : Parcelable

// Esta es la clase principal que representa un Ejercicio.
@Parcelize
data class Exercise(
    val id: Int,
    val uuid: String,
    val category: CategoryInfo,
    val muscles: List<MuscleInfo>,
    // La anotación @SerializedName es crucial. Le dice a Gson que, aunque en nuestro código
    // la propiedad se llama "musclesSecondary", en el JSON de la API se llama "muscles_secondary".
    // Esto nos permite usar nombres de variables más limpios en Kotlin.
    @SerializedName("muscles_secondary")
    val musclesSecondary: List<MuscleInfo>,
    val equipment: List<EquipmentInfo>,
    // La API de WGER organiza los nombres y descripciones en una lista de traducciones.
    val translations: List<Translation>
) : Parcelable
