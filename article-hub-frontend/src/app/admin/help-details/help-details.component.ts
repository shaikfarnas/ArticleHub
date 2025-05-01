import { Component, OnInit } from '@angular/core';
import { ThemeService } from 'src/app/services/theme.service';

@Component({
  selector: 'app-help-details',
  templateUrl: './help-details.component.html',
  styleUrls: ['./help-details.component.scss']
})
export class HelpDetailsComponent implements OnInit {

  constructor(public themeService:ThemeService){}
  ngOnInit(): void {
    throw new Error('Method not implemented.');
  }

}
