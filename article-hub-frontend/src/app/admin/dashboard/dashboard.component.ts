import { Component, OnInit } from '@angular/core';
import { DashboardService } from '../admin/dashboard.service';
import { ThemeService } from 'src/app/services/theme.service';


@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.scss']
})
export class DashboardComponent implements OnInit {
  userCount = 0;
  categoryCount = 0;
  articleCount = 0;

  constructor(private dashboardService: DashboardService, public themeService:ThemeService) {} 

  ngOnInit(): void {
    this.loadCounts();
  }

  loadCounts(): void {
    this.dashboardService.getCounts().subscribe((data) => {
      this.userCount = data.users;
      this.categoryCount = data.categories;
      this.articleCount = data.articles;
    });
  }
}
