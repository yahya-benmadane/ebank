import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-agent-home',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './agent-home.component.html',
  styleUrl: './agent-home.component.css',
})
export class AgentHomeComponent {}
