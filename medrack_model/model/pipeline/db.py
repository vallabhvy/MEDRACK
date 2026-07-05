from sqlalchemy import create_engine, Column, Integer, String, Float, Text, JSON, DateTime, LargeBinary
from sqlalchemy.orm import declarative_base, sessionmaker
from datetime import datetime


DATABASE_URL = "postgresql://postgres:xai@localhost:5432/medrack"

Base = declarative_base()


class PatientResult(Base):
    __tablename__ = "patient_results"

    id = Column(Integer, primary_key=True, autoincrement=True)
    rid = Column(String, nullable=False)
    raw_report = Column(Text)
    prediction = Column(String)
    confidence = Column(Float)
    explanation_tokens = Column(JSON)
    patient_report = Column(Text)
    timestamp = Column(DateTime, default=datetime.utcnow)
    status = Column(String, default="processed")

class PatientDocuments(Base):
    __tablename__ = "patient_documents"

    id = Column(Integer, primary_key=True, autoincrement=True)
    rid = Column(String, nullable=False)
    filename = Column(String)
    file_data = Column(LargeBinary)  # This stores the PDF bytes (BYTEA)
    uploaded_at = Column(DateTime, default=datetime.utcnow)

engine = create_engine(DATABASE_URL)
SessionLocal = sessionmaker(bind=engine)

def init_db():
    Base.metadata.create_all(engine)
    print("✔ Database tables created/updated successfully")

if __name__ == "__main__":
    init_db()