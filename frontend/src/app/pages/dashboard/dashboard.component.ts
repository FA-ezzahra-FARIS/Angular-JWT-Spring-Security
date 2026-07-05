import { AfterViewInit, Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { Chart, ChartConfiguration, registerables } from 'chart.js';
import { BankingApiService } from '../../core/banking-api.service';
import { DashboardStats } from '../../models/banking.models';

Chart.register(...registerables);

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit, AfterViewInit {
  @ViewChild('accountsChart') accountsChartRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('operationsChart') operationsChartRef!: ElementRef<HTMLCanvasElement>;

  stats: DashboardStats | null = null;
  private accountsChart?: Chart;
  private operationsChart?: Chart;

  constructor(private api: BankingApiService) {}

  ngOnInit() {
    this.api.getDashboardStats().subscribe(stats => {
      this.stats = stats;
      setTimeout(() => this.renderCharts(), 0);
    });
  }

  ngAfterViewInit() {}

  private renderCharts() {
    if (!this.stats) return;

    this.accountsChart?.destroy();
    this.operationsChart?.destroy();

    const accountsCfg: ChartConfiguration = {
      type: 'doughnut',
      data: {
        labels: this.stats.accountsByType.map(x => x.label),
        datasets: [{ data: this.stats.accountsByType.map(x => x.value), backgroundColor: ['#0d6efd', '#20c997'] }]
      },
      options: { responsive: true, plugins: { legend: { position: 'bottom' } } }
    };

    const operationsCfg: ChartConfiguration = {
      type: 'bar',
      data: {
        labels: this.stats.operationsByMonth.map(x => x.month),
        datasets: [{ label: 'Operations', data: this.stats.operationsByMonth.map(x => x.count), backgroundColor: '#6610f2' }]
      },
      options: { responsive: true, scales: { y: { beginAtZero: true } } }
    };

    this.accountsChart = new Chart(this.accountsChartRef.nativeElement, accountsCfg);
    this.operationsChart = new Chart(this.operationsChartRef.nativeElement, operationsCfg);
  }
}
