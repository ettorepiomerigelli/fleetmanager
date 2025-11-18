import {
  Component,
  OnInit,
  ViewChild,
  ElementRef,
  AfterViewInit,
} from '@angular/core';
import { Vehicle, VehicleService } from '../vehicle.service';

@Component({
  selector: 'app-vehicle-list',
  standalone: true,
  templateUrl: './vehicle-list.component.html',
  styleUrls: ['./vehicle-list.component.css'],
})
export class VehicleListComponent implements OnInit, AfterViewInit {
  vehicles: Vehicle[] = [];

  @ViewChild('tableBody', { static: true }) tableBody!: ElementRef<HTMLTableSectionElement>;

  constructor(private vehicleService: VehicleService) {}

  ngOnInit(): void {
    this.vehicleService.getVehicles().subscribe((data) => {
      this.vehicles = data;
      this.renderRows();
    });
  }

  ngAfterViewInit(): void {
    if (this.vehicles.length > 0) {
      this.renderRows();
    }
  }

  renderRows(): void {
    const tbody = this.tableBody.nativeElement;
    tbody.innerHTML = ''; // Pulisce eventuali righe esistenti

    for (const v of this.vehicles) {
      const tr = document.createElement('tr');

      const tdName = document.createElement('td');
      tdName.textContent = v.name;
      tr.appendChild(tdName);

      const tdType = document.createElement('td');
      tdType.textContent = v.type;
      tr.appendChild(tdType);

      const tdStatus = document.createElement('td');
      tdStatus.textContent = v.status;
      tr.appendChild(tdStatus);

      tbody.appendChild(tr);
    }
  }
}
