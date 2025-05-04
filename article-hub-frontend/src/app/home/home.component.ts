import { Component, OnInit } from '@angular/core';

import { ThemeService } from '../services/theme.service';
import { ArticleService } from '../services/article.service';
import { SnackbarService } from '../services/snackbar.service';
import { MatDialog, MatDialogConfig } from '@angular/material/dialog';
import { NgxUiLoaderService } from 'ngx-ui-loader';
import { Router } from '@angular/router';
import { GlobalConstants } from '../shared/global-constants';
import { ArticleDetailsComponent } from '../article-details/article-details.component';
@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent implements OnInit {

  responseMessage:any;
  articles:any;
  searchText:string= '';
 constructor(public themeService:ThemeService,
  private articleService:ArticleService,
  private snackbarService:SnackbarService,
  private dialog:MatDialog,
  private router:Router,
  private ngxService:NgxUiLoaderService) 
  
  { 
       this.ngxService.start();
       this.tableData();
  
  }
tableData(){
  this.articleService.getAllPublishedArticle().subscribe((response:any)=>{
    this.articles=response;
    this.ngxService.stop();
  },(error:any) => {
          console.log(error);
          this.ngxService.stop();
          
          // Display the specific message from the backend if it exists
          if (error.error?.message) {
            this.responseMessage = error.error.message;
          } else {
            this.responseMessage = GlobalConstants.genericError;
          }
  
          // Show the error message in the snackbar
          this.snackbarService.openSnackBar(this.responseMessage);
        })
}
filteredItems():any{
  return this.articles?.filter(item=>
    item.title.toLowerCase().includes(this.searchText.toLowerCase()) ||
    item.categoryName.toLowerCase().includes(this.searchText.toLowerCase()))
  
}
  changeTheme(color:any){
    this.themeService.setTheme(color);
  }
  ngOnInit(): void {
  }

  handleViewAction(values:any){
    const dialogConfig=new MatDialogConfig();
    dialogConfig.data={
      action:'Edit',
      data:values
    };
    dialogConfig.width="850px";
    const dialogRef=this.dialog.open(ArticleDetailsComponent,dialogConfig);
    this.router.events.subscribe(()=>{
      dialogRef.close();
    })
  }

}
