package eu.esa.opt.dataio.s3.meris.reprocessing;

import org.esa.snap.core.datamodel.Product;
import org.esa.snap.core.gpf.Operator;
import org.esa.snap.core.gpf.OperatorException;
import org.esa.snap.core.gpf.OperatorSpi;
import org.esa.snap.core.gpf.annotations.OperatorMetadata;
import org.esa.snap.core.gpf.annotations.SourceProduct;
import org.esa.snap.core.gpf.annotations.TargetProduct;
import org.esa.snap.core.util.ProductUtils;

/**
 * Provides the adaptation of MERIS L1b products from 4th to 3rd reprocessing.
 *
 * @author olafd
 */
@OperatorMetadata(alias = "Meris.Adapt.4To3",
        category = "Optical/Preprocessing",
        version = "1.0",
        authors = "Olaf Danne",
        copyright = "(c) 2021 by Brockmann Consult",
        description = "Provides the adaptation of MERIS L1b products from 4th to 3rd reprocessing.")
public class Meris4thTo3rdReprocessingOp extends Operator {

    @SourceProduct(alias = "sourceProduct",
            label = "MERIS L1b 4th reprocessing product",
            description = "The MERIS L1b 4th reprocessing source product.")
    private Product sourceProduct;

    @TargetProduct(description = "The target product.")
    private Product targetProduct;



    @Override
    public void initialize() throws OperatorException {
        final boolean inputProductIsValid = validateInputProduct();
        if (!inputProductIsValid) {
            throw new OperatorException("Input is not a valid MERIS L1b 4th reprocessing product");
        }

        // adapt to 3rd reprocessing...
        Meris3rd4thReprocessingAdapter reprocessingAdapter = new Meris3rd4thReprocessingAdapter();
        targetProduct = reprocessingAdapter.convertToLowerVersion(sourceProduct);
    }

    private boolean validateInputProduct() {
        final String sourceProductType =
                ProductUtils.getOriginalFromDerivedProductType(sourceProduct.getProductType());
        return sourceProductType.startsWith("ME_1");
    }

    /**
     * The Service Provider Interface (SPI) for the operator.
     * It provides operator meta-data and is a factory for new operator instances.
     */
    public static class Spi extends OperatorSpi {

        public Spi() {
            super(Meris4thTo3rdReprocessingOp.class);
        }
    }
}
