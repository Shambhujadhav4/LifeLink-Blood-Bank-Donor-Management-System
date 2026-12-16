import fitz # PyMuPDF
import os
from typing import Tuple, List
from app.core.exceptions import DocumentProcessingError

class DocumentProcessor:
    def __init__(self):
        pass

    def inspect_file(self, file_path: str) -> Tuple[bool, int, str]:
        """
        Inspects file, returns (is_digital_pdf, page_count, file_type).
        """
        if not os.path.exists(file_path):
            raise DocumentProcessingError(f"File not found at path: {file_path}")

        ext = os.path.splitext(file_path)[1].lower()

        if ext == ".pdf":
            try:
                doc = fitz.open(file_path)
                page_count = len(doc)
                total_chars = sum(len(page.get_text()) for page in doc)
                is_digital = total_chars > 50 # If more than 50 text chars exist, it's digital
                doc.close()
                return is_digital, page_count, "pdf"
            except Exception as e:
                raise DocumentProcessingError(f"Corrupted or invalid PDF document: {str(e)}")
        elif ext in (".png", ".jpg", ".jpeg"):
            return False, 1, "image"
        else:
            raise DocumentProcessingError(f"Unsupported file format: {ext}")

    def extract_text_blocks(self, file_path: str) -> List[str]:
        """
        Extracts plain text lines from digital PDF.
        """
        doc = fitz.open(file_path)
        all_lines = []
        for page in doc:
            text = page.get_text("text")
            for line in text.splitlines():
                stripped = line.strip()
                if stripped:
                    all_lines.append(stripped)
        doc.close()
        return all_lines
