#include "stdafx.h"
#include "common.h"
#include <string>
#include <opencv2/core/utils/logger.hpp>
#include <random>
#include <fstream> 
#include <iostream>

using namespace cv;
using namespace std;

struct ObjectFeatures {
    int area;
    float thinness;
    float aspectRatio;
    int meanBrightness;
    string classification;
};

Mat extractBrightnessChannel(const Mat& img) {
    Mat v(img.rows, img.cols, CV_8UC1);

    for (int i = 0; i < img.rows; i++) {
        for (int j = 0; j < img.cols; j++) {
            Vec3b pixel = img.at<Vec3b>(i, j);
            float r = (float)pixel[2] / 255;
            float g = (float)pixel[1] / 255;
            float b = (float)pixel[0] / 255;

            float M = max(max(r, g), b);
            float V = M;

            v.at<uchar>(i, j) = (uchar)(V * 255);
        }
    }

    return v;
}

int* calculateHistrogram(Mat img) {
    int* histogram = (int*)calloc(256, sizeof(int));

    for (int i = 0; i < img.rows; i++) {
        for (int j = 0; j < img.cols; j++) {
            int pixel = (int)img.at<uchar>(i, j);
            histogram[pixel]++;
        }
    }
    return histogram;
    free(histogram);
}

Mat binarizareAutomata(const Mat& img) {
    int* hist = calculateHistrogram(img);
    int total = img.rows * img.cols;

    float sum = 0;
    for (int t = 0; t < 256; t++)
        sum += t * hist[t];

    float sumB = 0;
    int wB = 0;
    int wF = 0;

    float varMax = 0;
    int threshold = 0;

    for (int t = 0; t < 256; t++) {
        wB += hist[t];               
        if (wB == 0) continue;

        wF = total - wB;             
        if (wF == 0) break;

        sumB += t * hist[t];

        float mB = sumB / wB;        
        float mF = (sum - sumB) / wF;

        float varBetween = (float)wB * (float)wF * (mB - mF) * (mB - mF);

        if (varBetween > varMax) {
            varMax = varBetween;
            threshold = t;
        }
    }

    Mat result = Mat::zeros(img.size(), CV_8UC1);
    for (int i = 0; i < img.rows; i++) {
        for (int j = 0; j < img.cols; j++) {
            result.at<uchar>(i, j) = img.at<uchar>(i, j) > threshold ? 255 : 0;
        }
    }

    free(hist);
    return result;
}

vector<vector<Point>> labelObjects(const Mat& binary, Mat& labeled) {
    int label = 1;
    labeled = Mat::zeros(binary.size(), CV_32SC1);
    vector<vector<Point>> objects;

    int di[8] = { -1, -1, -1, 0, 0, 1, 1, 1 };
    int dj[8] = { -1, 0, 1, -1, 1, -1, 0, 1 };

    for (int i = 0; i < binary.rows; i++) {
        for (int j = 0; j < binary.cols; j++) {
            if (binary.at<uchar>(i, j) == 255 && labeled.at<int>(i, j) == 0) {
                vector<Point> obj;
                queue<Point> q;
                q.push(Point(j, i));
                labeled.at<int>(i, j) = label;

                while (!q.empty()) {
                    Point p = q.front(); q.pop();
                    obj.push_back(p);
                    for (int k = 0; k < 8; k++) {
                        int ni = p.y + di[k], nj = p.x + dj[k];
                        if (ni >= 0 && ni < binary.rows && nj >= 0 && nj < binary.cols) {
                            if (binary.at<uchar>(ni, nj) == 255 && labeled.at<int>(ni, nj) == 0) {
                                labeled.at<int>(ni, nj) = label;
                                q.push(Point(nj, ni));
                            }
                        }
                    }
                }
                objects.push_back(obj);
                label++;
            }
        }
    }
    return objects;
}

Mat dilatare(Mat img) {
    Mat result = img.clone();
    int di[8] = { -1,-1,-1,0,0,1,1,1 };
    int dj[8] = { -1,0,1,-1,1,-1,0,1 };

    for (int i = 1; i < img.rows - 1; i++) {
        for (int j = 1; j < img.cols - 1; j++) {
            if (img.at<uchar>(i, j) == 255) {
                result.at<uchar>(i, j) = 255;
                for (int k = 0; k < 8; k++) {
                    int newi = i + di[k];
                    int newj = j + dj[k];
                    result.at<uchar>(newi, newj) = 255;
                }
            }
        }
    }

    return result;
}

Mat eroziune(Mat img) {
    Mat result = img.clone();
    int di[8] = { -1,-1,-1,0,0,1,1,1 };
    int dj[8] = { -1,0,1,-1,1,-1,0,1 };

    for (int i = 1; i < img.rows - 1; i++) {
        for (int j = 1; j < img.cols - 1; j++) {
            if (img.at<uchar>(i, j) == 0) {
                result.at<uchar>(i, j) = 0;
                for (int k = 0; k < 8; k++) {
                    int newi = i + di[k];
                    int newj = j + dj[k];
                    result.at<uchar>(newi, newj) = 0;
                }
            }
        }
    }

    return result;
}

Mat filtruGaussian(Mat img, float dev) {
    Mat result = img.clone();

    int size = 5;
    int offset = size / 2;

    float** mat = (float**)calloc(size, sizeof(float*));
    for (int i = 0; i < size; i++) {
        mat[i] = (float*)calloc(size, sizeof(float));
    }

    float sum = 0.0f;
    for (int i = 0; i < size; i++) {
        for (int j = 0; j < size; j++) {
            int x = i - offset;
            int y = j - offset;
            mat[i][j] = (1.0f / (2 * CV_PI * dev * dev)) * exp(-(x * x + y * y) / (2 * dev * dev));
            sum += mat[i][j];
        }
    }

    for (int i = offset; i < img.rows - offset; i++) {
        for (int j = offset; j < img.cols - offset; j++) {
            float val = 0.0f;
            for (int ki = -offset; ki <= offset; ki++) {
                for (int kj = -offset; kj <= offset; kj++) {
                    val += img.at<uchar>(i + ki, j + kj) * mat[ki + offset][kj + offset];
                }
            }
            result.at<uchar>(i, j) = (uchar)(val / sum);
        }
    }

    for (int i = 0; i < size; i++) {
        free(mat[i]);
    }
    free(mat);

    return result;
}

ObjectFeatures computeFeatures(const vector<Point>& obj, const Mat& brightness) {
    ObjectFeatures f;

    f.area = (int)obj.size();

    float perimeter = arcLength(obj, true);
    f.thinness = (float)(4 * CV_PI * f.area) / (perimeter * perimeter);

    int cmin = INT_MAX, cmax = INT_MIN;
    int rmin = INT_MAX, rmax = INT_MIN;

    for (const Point& p : obj) {
        cmin = min(cmin, p.x);
        cmax = max(cmax, p.x);
        rmin = min(rmin, p.y);
        rmax = max(rmax, p.y);
    }

    f.aspectRatio = (float)(cmax - cmin + 1) / (rmax - rmin + 1);

    int sumBrightness = 0;
    for (Point p : obj)
        sumBrightness += brightness.at<uchar>(p);
    f.meanBrightness = sumBrightness / f.area;

    if (f.area < 200 && f.meanBrightness > 130)
        f.classification = "Stea";
    else if (f.area > 300 && f.thinness < 0.7)
        f.classification = "Galaxie";
    else
        f.classification = "Necunoscut";

    return f;
}

void showIdentifiedObjects(const Mat& src, const vector<vector<Point>>& objects, const vector<ObjectFeatures>& features) {
    Mat result = src.clone();

    for (size_t i = 0; i < objects.size(); i++) {
        Scalar color;
        string label;

        if (features[i].classification == "Stea") {
            color = Scalar(255, 255, 0); 
            label = "Stea";
        }
        else if (features[i].classification == "Galaxie") {
            color = Scalar(0, 0, 255); 
            label = "Galaxie";
        }
        else {
            continue; 
        }

        Rect bbox = boundingRect(objects[i]);
        stringstream ss;
        ss << label << " #" << i + 1;

        putText(result, ss.str(), Point(bbox.x, bbox.y - 5), FONT_HERSHEY_SIMPLEX, 0.5, color, 1);
    }

    Mat smallDisplay;
    resize(result, smallDisplay, Size(), 0.5, 0.5);
    imshow("Obiecte identificate (Stele si Galaxii)", smallDisplay);
    imwrite("obiecte_identificate.jpg", result);
}


int main() {
    cv::utils::logging::setLogLevel(cv::utils::logging::LOG_LEVEL_SILENT);

    char fname[MAX_PATH];
    while (openFileDlg(fname)) {
        Mat img = imread(fname);
        if (img.empty()) {
            cout << "Nu s-a putut incarca imaginea." << endl;
            continue;
        }
        Mat smallDisplay;

        resize(img, smallDisplay, Size(), 0.5, 0.5);
        imshow("Imagine originala", smallDisplay);

        Mat brightness = extractBrightnessChannel(img);
        resize(brightness, smallDisplay, Size(), 0.5, 0.5);
        //imshow("Imaginea in HSV - brightness", smallDisplay);

        brightness = filtruGaussian(brightness, 2.0);
        resize(brightness, smallDisplay, Size(), 0.5, 0.5);
        //imshow("Imaginea dupa gaussianblur", smallDisplay);

        Mat binary = binarizareAutomata(brightness);
        resize(binary, smallDisplay, Size(), 0.5, 0.5);
        //imshow("Imagine binarizata", smallDisplay);

        binary = dilatare(binary);
        binary = dilatare(binary);
        binary = dilatare(binary);
        resize(binary, smallDisplay, Size(), 0.5, 0.5);
       // imshow("Imagine dupa 3 dilatari", smallDisplay);

        binary = eroziune(binary);
        binary = eroziune(binary);
        binary = eroziune(binary);
        resize(binary, smallDisplay, Size(), 0.5, 0.5);
        //imshow("Imagine dupa 3 eroziuni", smallDisplay);

        Mat labeled;
        vector<vector<Point>> objects = labelObjects(binary, labeled);

        vector<ObjectFeatures> features;
        for (int i = 0; i < objects.size(); i++) {
            ObjectFeatures f = computeFeatures(objects[i], brightness);
            features.push_back(f);
            cout << "Obiect " << i + 1 << ": Arie=" << f.area
                << ", Thinness=" << f.thinness
                << ", Brightness=" << f.meanBrightness
                << ", AR=" << f.aspectRatio
                << ", Clasificat ca: " << f.classification << endl;
        }

        showIdentifiedObjects(img, objects, features);
        waitKey(0);
    }
    return 0;
}
