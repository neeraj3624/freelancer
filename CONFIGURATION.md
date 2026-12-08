# Configuration

Set credentials outside the repository before running the application:

| Environment variable | Purpose | Default |
| --- | --- | --- |
| `DB_URL` | MySQL connection URL | `jdbc:mysql://localhost:3306/a` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | Empty |
| `GROQ_API_KEY` | Groq API access | Empty |
| `GEMINI_API_KEY` | Gemini API access | Empty |
| `HUGGINGFACE_API_KEY` | Hugging Face API access | Empty |

AI API keys are optional at startup, but the corresponding integrations
require a key when used.
