import * as express from 'express';
import { Request, Response, NextFunction } from 'express';

const app = (express as any).default ? (express as any).default() : express();
const port = 3000;

// Logging middleware
app.use((req: Request, res: Response, next: NextFunction) => {
  console.log(`Request: ${req.method} ${req.url}`);
  next();
});

// JSON middleware
app.use(express.json());

// Test endpoint
app.get('/api/hello', (req: Request, res: Response) => {
  res.json({ message: 'Hello from server!' });
});

// Error handler
app.use((err: any, req: Request, res: Response, next: NextFunction) => {
  console.error('Server error:', err);
  res.status(500).json({ error: 'Internal Server Error' });
});

// Avvio server
app.listen(port, (error?: any) => {
  if (error) console.error('Error starting server:', error);
  else console.log(`Server running on port ${port}`);
});
