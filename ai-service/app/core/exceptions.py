from fastapi import HTTPException, status

class DocumentProcessingError(HTTPException):
    def __init__(self, detail: str = "Error processing document file"):
        super().__init__(status_code=status.HTTP_422_UNPROCESSABLE_ENTITY, detail=detail)

class OCRExtractionError(HTTPException):
    def __init__(self, detail: str = "OCR text extraction failed"):
        super().__init__(status_code=status.HTTP_422_UNPROCESSABLE_ENTITY, detail=detail)

class UnitConversionError(ValueError):
    """Raised when an invalid or unscientific unit conversion is attempted."""
    pass

class IncompatibleAnalyteError(ValueError):
    """Raised when incompatible laboratory testing methods or analytes are compared."""
    pass
