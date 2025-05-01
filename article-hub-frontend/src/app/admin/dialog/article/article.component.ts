import { Component, EventEmitter, Inject, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { CategoryService } from 'src/app/services/category.service';
import { SnackbarService } from 'src/app/services/snackbar.service';
import { ThemeService } from 'src/app/services/theme.service';
import { ArticleService } from 'src/app/services/article.service';
import { NgxUiLoaderService } from 'ngx-ui-loader';
import { GlobalConstants } from 'src/app/shared/global-constants';

@Component({
  selector: 'app-article',
  templateUrl: './article.component.html',
  styleUrls: ['./article.component.scss']
})
export class ArticleComponent implements OnInit {
  onAddArticle = new EventEmitter();
  onEditArticle = new EventEmitter();
  articleForm: FormGroup;
  dialogAction: string = "Add";
  action: string = "Add";
  categorys: any;
  responseMessage: any;

  constructor(
    @Inject(MAT_DIALOG_DATA) public dialogData: any,
    private formBuilder: FormBuilder,
    private categoryService: CategoryService,
    public dialogRef: MatDialogRef<ArticleComponent>,
    private snackbarService: SnackbarService,
    public themeService: ThemeService,
    private artickeService: ArticleService,
    private ngxService: NgxUiLoaderService
  ) { }

  ngOnInit(): void {
    this.articleForm = this.formBuilder.group({
      title: [null, [Validators.required]],
      content: [null, [Validators.required]],
      categoryId: [null, [Validators.required]],
      status: [null, [Validators.required]]
    });

    if (this.dialogData.action === 'Edit') {
      this.dialogAction = "Edit";
      this.action = "Update";
      this.articleForm.patchValue(this.dialogData.data);
    }

    this.getAllCategory();
    this.ngxService.start();
  }

  getAllCategory() {
    this.categoryService.getAllCategory().subscribe((response) => {
      this.categorys = response;
      this.ngxService.stop();
    }, (error: any) => {
      this.ngxService.stop();
      console.error(error);
      this.responseMessage = error.error?.message || GlobalConstants.genericError;
      this.snackbarService.openSnackBar(this.responseMessage, GlobalConstants.error);
    });
  }

  handleSubmit(): void {
    if (this.dialogAction === "Edit") {
      this.edit();
    } else {
      this.add();
    }
  }

  add() {
    this.ngxService.start();
    const formData = this.articleForm.value;
    const data = {
      title: formData.title,
      content: formData.content,
      categoryId: formData.categoryId,
      status: formData.status
    };

    this.artickeService.addNewArticle(data).subscribe((response: any) => {
      this.dialogRef.close();
      this.ngxService.stop();
      this.onAddArticle.emit();
      this.responseMessage = response.message;  // ✅ FIXED
      this.snackbarService.openSnackBar(this.responseMessage);
    }, (error: any) => {
      this.dialogRef.close();
      this.ngxService.stop();
      console.error(error);
      this.responseMessage = error.error?.message || GlobalConstants.genericError;
      this.snackbarService.openSnackBar(this.responseMessage, GlobalConstants.error);
    });
  }

  edit() {
    this.ngxService.start();
    const formData = this.articleForm.value;
    const data = {
      id: this.dialogData.data.id,
      title: formData.title,
      content: formData.content,
      categoryId: formData.categoryId,
      status: formData.status
    };

    this.artickeService.updateArticle(data).subscribe((response: any) => {
      this.dialogRef.close();
      this.ngxService.stop();
      this.onEditArticle.emit();
      this.responseMessage = response.message;  // ✅ FIXED
      this.snackbarService.openSnackBar(this.responseMessage);
    }, (error: any) => {
      this.dialogRef.close();
      this.ngxService.stop();
      console.error(error);
      this.responseMessage = error.error?.message || GlobalConstants.genericError;
      this.snackbarService.openSnackBar(this.responseMessage, GlobalConstants.error);
    });
  }
}
