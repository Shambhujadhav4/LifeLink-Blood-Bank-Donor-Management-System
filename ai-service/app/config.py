from pydantic_settings import BaseSettings
from typing import Optional

class Settings(BaseSettings):
    APP_NAME: str = "LifeLink LabInsight AI Service"
    APP_VERSION: str = "1.0.0"
    ENVIRONMENT: str = "production"
    DEBUG: bool = False
    PORT: int = 8001
    
    # Internal Service Authentication Key (between Spring Boot and FastAPI)
    AI_SERVICE_API_KEY: str = "lifelink-internal-ai-service-key-secure"
    
    # OCR & Processing Settings
    TESSERACT_CMD: Optional[str] = None
    OCR_DPI: int = 300
    EXTRACTION_CONFIDENCE_THRESHOLD: float = 0.70
    
    # Optional LLM Integration (Disabled by default, 100% deterministic fallback)
    ENABLE_EXTERNAL_LLM: bool = False
    LLM_PROVIDER: Optional[str] = None
    LLM_API_KEY: Optional[str] = None
    
    class Config:
        env_file = ".env"
        extra = "ignore"

settings = Settings()
