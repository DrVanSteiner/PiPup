package nl.rogro82.pipup

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonSubTypes
import com.fasterxml.jackson.annotation.JsonTypeInfo

data class PopupProps(
    val duration: Int = DEFAULT_DURATION,
    val position: Position = DEFAULT_POSITION,
    val backgroundColor: String = DEFAULT_BACKGROUND_COLOR,
    val title: String? = null,
    val titleSize: Float = 14f,
    val titleColor: String = DEFAULT_TITLE_COLOR,
    val message: String? = null,
    val messageSize: Float = DEFAULT_MESSAGE_SIZE,
    val messageColor: String = DEFAULT_MESSAGE_COLOR,
    val media: Media? = null,
    // optional id, sent back with every callback so the receiver knows which popup answered
    val id: String? = null,
    // buttons shown below the message; selecting one POSTs {"id": ..., "action": <button id>} to callbackUrl
    val buttons: List<Button>? = null,
    // url that receives the answer (e.g. a Home Assistant webhook)
    val callbackUrl: String? = null,
    // rounded corners of the popup card in dp (0 = square corners as before)
    val cornerRadius: Float = DEFAULT_CORNER_RADIUS,
    // background of the selected button
    val buttonColor: String = DEFAULT_BUTTON_COLOR,
    // icon left of the text: an emoji such as "🌙", or an image url (http/https)
    val icon: String? = null,
    // icon size in dp
    val iconSize: Float = DEFAULT_ICON_SIZE
) {
    data class Button(
        val id: String,
        val label: String? = null
    )

    @get:JsonIgnore
    val hasButtons: Boolean
        get() = !buttons.isNullOrEmpty()

    @JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.WRAPPER_OBJECT)
    @JsonSubTypes(
        JsonSubTypes.Type(Media.Video::class, name = "video"),
        JsonSubTypes.Type(Media.Image::class, name = "image"),
        JsonSubTypes.Type(Media.Web::class, name = "web")
    )
    sealed class Media {
        data class Video(val uri: String, val width: Int = DEFAULT_MEDIA_WIDTH): Media()
        data class Image(val uri: String, val width: Int = DEFAULT_MEDIA_WIDTH): Media()
        data class Web(val uri: String, val width: Int = 640, val height: Int = 480): Media()
        data class Bitmap(val image: android.graphics.Bitmap, val width: Int = DEFAULT_MEDIA_WIDTH): Media()
    }

    enum class Position(index: Int) {
        TopRight(0),
        TopLeft(1),
        BottomRight(2),
        BottomLeft(3),
        Center(4)
    }

    companion object {
        const val DEFAULT_DURATION: Int = 30
        const val DEFAULT_BACKGROUND_COLOR = "#CC000000"
        const val DEFAULT_TITLE_SIZE = 16f
        const val DEFAULT_TITLE_COLOR = "#ffffff"
        const val DEFAULT_MESSAGE_SIZE = 12f
        const val DEFAULT_MESSAGE_COLOR = "#ffffff"
        const val DEFAULT_MEDIA_WIDTH = 480
        const val DEFAULT_CORNER_RADIUS = 16f
        const val DEFAULT_ICON_SIZE = 56f
        const val DEFAULT_BUTTON_COLOR = "#FF1E88E5"

        val DEFAULT_POSITION: Position = Position.TopRight
    }
}