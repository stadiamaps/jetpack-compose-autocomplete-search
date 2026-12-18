package com.stadiamaps.autocomplete

import com.stadiamaps.api.infrastructure.Serializer
import com.stadiamaps.api.models.FeaturePropertiesV2
import com.stadiamaps.api.models.GeocodingGeoJSONFeature
import com.stadiamaps.api.models.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchResultCompatibilityTest {
  @Test
  fun forwardSearchPreservesCoordinatesDuringConversion() {
    val feature =
        requireNotNull(
            Serializer.moshi
                .adapter(GeocodingGeoJSONFeature::class.java)
                .fromJson(
                    """
                    {"type":"Feature","geometry":{"type":"Point","coordinates":[24.693912,59.401347]},
                     "properties":{"gid":"whosonfirst:locality:101748153","name":"Tallinn",
                                   "layer":"locality","accuracy":"centroid","country":"Estonia"}}
                    """
                        .trimIndent()))

    val result = requireNotNull(feature.upcast())

    assertEquals("Tallinn", result.properties.name)
    assertEquals(Point(listOf(24.693912, 59.401347), "Point"), result.geometry)
  }

  @Test
  fun autocompleteResultWithoutGeometryHasNoCenter() {
    val feature =
        requireNotNull(
            Serializer.moshi
                .adapter(FeaturePropertiesV2::class.java)
                .fromJson(
                    """
                    {"type":"Feature","geometry":null,"bbox":null,
                     "properties":{"gid":"whosonfirst:locality:101748153","name":"Tallinn",
                                   "layer":"locality","precision":"centroid"}}
                    """
                        .trimIndent()))

    assertNull(feature.center())
  }
}
