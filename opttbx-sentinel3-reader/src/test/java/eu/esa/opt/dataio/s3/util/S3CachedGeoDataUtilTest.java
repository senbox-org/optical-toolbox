package eu.esa.opt.dataio.s3.util;

import com.bc.ceres.annotation.STTM;
import eu.esa.snap.core.dataio.cache.DataBuffer;
import eu.esa.snap.core.dataio.cache.ProductCache;
import org.esa.snap.core.datamodel.Band;
import org.esa.snap.core.datamodel.ProductData;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.AdditionalMatchers.aryEq;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;


public class S3CachedGeoDataUtilTest {


    @Test
    @STTM("SNAP-4200")
    public void test_readCachedRawDataAsDouble() throws Exception {
        ProductCache productCache = mock(ProductCache.class);

        doAnswer(invocation -> {
            DataBuffer buffer = invocation.getArgument(3);
            ProductData data = buffer.getData();

            data.setElemFloatAt(0, 1.0f);
            data.setElemFloatAt(1, 2.5f);
            data.setElemFloatAt(2, -3.0f);
            data.setElemFloatAt(3, 4.25f);
            data.setElemFloatAt(4, 5.5f);
            data.setElemFloatAt(5, 6.75f);

            return null;
        }).when(productCache).read(eq("longitude"), any(int[].class), any(int[].class), any(DataBuffer.class));

        double[] result = S3CachedGeoDataUtil.readCachedRawDataAsDouble(
                productCache, "longitude", 3, 2, ProductData.TYPE_FLOAT32
        );

        assertArrayEquals(new double[]{1.0, 2.5, -3.0, 4.25, 5.5, 6.75}, result, 1.0e-8);
        verify(productCache).read(eq("longitude"), aryEq(new int[]{0, 0}), aryEq(new int[]{2, 3}), any(DataBuffer.class));
    }

    @Test
    @STTM("SNAP-4200")
    public void test_readCachedGeophysicalBandAsDouble() throws Exception {
        ProductCache productCache = mock(ProductCache.class);
        Band band = new Band("latitude", ProductData.TYPE_FLOAT32, 2, 2);
        band.setScalingFactor(2.0);
        band.setScalingOffset(10.0);

        doAnswer(invocation -> {
            DataBuffer buffer = invocation.getArgument(3);
            ProductData data = buffer.getData();

            data.setElemFloatAt(0, 1.0f);
            data.setElemFloatAt(1, 2.0f);
            data.setElemFloatAt(2, 3.0f);
            data.setElemFloatAt(3, 4.0f);

            return null;
        }).when(productCache).read(eq("latitude"), any(int[].class), any(int[].class), any(DataBuffer.class));

        double[] result = S3CachedGeoDataUtil.readCachedGeophysicalBandAsDouble(productCache, band);

        assertArrayEquals(new double[]{12.0, 14.0, 16.0, 18.0}, result, 1.0e-8);
        verify(productCache).read(eq("latitude"), aryEq(new int[]{0, 0}), aryEq(new int[]{2, 2}), any(DataBuffer.class));
    }

    @Test
    @STTM("SNAP-4200")
    public void test_readCachedRawDataAsDouble_usesLayerAwareReader() throws Exception {
        S3CacheDataReader cacheReader = mock(S3CacheDataReader.class);

        doAnswer(invocation -> {
            DataBuffer buffer = invocation.getArgument(3);
            ProductData data = buffer.getData();
            data.setElemFloatAt(0, 7.0f);
            data.setElemFloatAt(1, 8.0f);
            data.setElemFloatAt(2, 9.0f);
            data.setElemFloatAt(3, 10.0f);
            return null;
        }).when(cacheReader).readCacheData(eq("longitude_channel_2"), any(int[].class), any(int[].class), any(DataBuffer.class));

        double[] result = S3CachedGeoDataUtil.readCachedRawDataAsDouble(
                cacheReader, "longitude_channel_2", 2, 2, ProductData.TYPE_FLOAT32
        );

        assertArrayEquals(new double[]{7.0, 8.0, 9.0, 10.0}, result, 1.0e-8);
        verify(cacheReader).readCacheData(eq("longitude_channel_2"), aryEq(new int[]{0, 0}), aryEq(new int[]{2, 2}), any(DataBuffer.class));
    }

    @Test
    @STTM("SNAP-4200")
    public void test_readCachedGeophysicalBandAsDouble_usesLayerAwareReader() throws Exception {
        S3CacheDataReader cacheReader = mock(S3CacheDataReader.class);
        Band band = new Band("latitude_channel_2", ProductData.TYPE_FLOAT32, 2, 1);
        band.setScalingFactor(3.0);
        band.setScalingOffset(-1.0);

        doAnswer(invocation -> {
            DataBuffer buffer = invocation.getArgument(3);
            ProductData data = buffer.getData();
            data.setElemFloatAt(0, 2.0f);
            data.setElemFloatAt(1, 4.0f);
            return null;
        }).when(cacheReader).readCacheData(eq("latitude_channel_2"), any(int[].class), any(int[].class), any(DataBuffer.class));

        double[] result = S3CachedGeoDataUtil.readCachedGeophysicalBandAsDouble(cacheReader, band);

        assertArrayEquals(new double[]{5.0, 11.0}, result, 1.0e-8);
        verify(cacheReader).readCacheData(eq("latitude_channel_2"), aryEq(new int[]{0, 0}), aryEq(new int[]{1, 2}), any(DataBuffer.class));
    }


    @Test
    @STTM("SNAP-4104,SNAP-4400")
    public void test_readCachedScaledDataAsDouble_usesRawSourceTypeAndScaling() throws Exception {
        S3CacheDataReader cacheReader = mock(S3CacheDataReader.class);

        doAnswer(invocation -> {
            DataBuffer buffer = invocation.getArgument(3);
            ProductData data = buffer.getData();
            assertEquals(ProductData.TYPE_INT32, data.getType());
            data.setElemIntAt(0, -86_986_625);
            data.setElemIntAt(1, 27_557_635);
            return null;
        }).when(cacheReader).readCacheData(eq("TP_longitude"), any(int[].class), any(int[].class), any(DataBuffer.class));

        double[] result = S3CachedGeoDataUtil.readCachedScaledDataAsDouble(
                cacheReader, "TP_longitude", 2, 1, ProductData.TYPE_INT32, 1.0e-6, 0.0
        );

        assertArrayEquals(new double[]{-86.986625, 27.557635}, result, 1.0e-8);
        verify(cacheReader).readCacheData(eq("TP_longitude"), aryEq(new int[]{0, 0}), aryEq(new int[]{1, 2}), any(DataBuffer.class));
    }

    @Test
    @STTM("SNAP-4400")
    public void test_readCachedScaledDataAsDouble_returnsRawData_whenScalingIsNotRequired() throws Exception {
        S3CacheDataReader cacheReader = mock(S3CacheDataReader.class);

        doAnswer(invocation -> {
            ProductData data = invocation.<DataBuffer>getArgument(3).getData();
            data.setElemIntAt(0, -42);
            data.setElemIntAt(1, 7);
            return null;
        }).when(cacheReader).readCacheData(eq("TP_latitude"), any(int[].class), any(int[].class), any(DataBuffer.class));

        double[] result = S3CachedGeoDataUtil.readCachedScaledDataAsDouble(
                cacheReader, "TP_latitude", 2, 1, ProductData.TYPE_INT32, 1.0, 0.0
        );

        assertArrayEquals(new double[]{-42.0, 7.0}, result, 1.0e-8);
        verify(cacheReader).readCacheData(eq("TP_latitude"), aryEq(new int[]{0, 0}), aryEq(new int[]{1, 2}), any(DataBuffer.class));
    }
}
