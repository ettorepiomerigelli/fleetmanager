import { Component, signal } from '@angular/core';
import { RouterOutlet} from '@angular/router';

@Component({
  selector: 'app-***REMOVED***',
  standalone: true,
  imports: [
    RouterOutlet,
  ],
  // Rimosso JwtInterceptor dai providers
  templateUrl: './app.html',
  styleUrls: ['./app.css']
})
export class App {
  protected readonly title = signal('fleetmanager-frontend');
}
